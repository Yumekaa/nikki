# 010 チャット入力をRoomに保存する

## 目的

今日のチャット画面で入力したユーザ発言を、RoomへMessageとして保存できるようにする。

## 背景

008で今日のチャット画面UI、009で返信不要トグルを追加した。次に、送信操作でユーザ発言をローカルの正本であるRoomへ保存し、保存済みMessageを画面に表示できるようにする。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/issues/004-implement-log-date-calculation.md`
- `docs/issues/005-create-room-schema.md`
- `docs/issues/006-create-message-repository.md`
- `docs/issues/008-create-today-chat-screen.md`
- `docs/issues/009-add-reply-not-required-toggle.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/code-guidelines.md`
- `docs/ui-guidelines.md`

## 対象範囲

- 今日のチャット画面用ViewModelを作成する
- `MessageRepository` をViewModelから使う
- 送信時にユーザMessageをRoomへ保存する
- 保存済みMessageを今日のチャット画面へ表示する
- 返信不要トグルの状態を `replyRequested` に反映する
- 入力欄は送信後にクリアする

## 対象外

- AI応答API呼び出し
- AI応答Messageの保存
- エラー表示の作り込み
- DIフレームワーク導入
- 日付別履歴画面
- リモートGit操作・履歴改変

## 実装タスク

- [x] ViewModel用依存関係を追加する
- [x] 今日のチャット画面用UI Stateを作成する
- [x] `TodayChatViewModel` を作成する
- [x] ViewModelから `MessageRepository` を使ってMessageを保存する
- [x] `replyNotRequired` から `replyRequested` を計算する
- [x] 保存済みMessageをFlowで購読して画面表示へ反映する
- [x] `MainActivity` でRoom Database / Repository / ViewModelを接続する
- [x] 必要な確認を実行する

## 受け入れ条件

- [x] 送信ボタン押下でユーザ入力がRoomに保存される
- [x] 保存されたMessageが今日のチャット画面に表示される
- [x] 保存されるMessageの `role` が `user` になる
- [x] 返信不要トグルOFFでは `replyRequested = true` になる
- [x] 返信不要トグルONでは `replyRequested = false` になる
- [x] 送信後に入力欄が空になる
- [x] UIがRoom DAOを直接呼んでいない
- [x] このイシューではAI応答API、AI応答Message保存、Backend連携が実装されていない

## 確認方法

- Android Unit Testまたはビルド相当のGradleタスクが成功すること
- 手動確認では、画面から短文を送信して吹き出しとして表示されることを確認する

## 影響範囲

- UI: 今日のチャット画面
- Android: ViewModel、Repository接続、Room保存
- Backend: なし
- DB: Message / DailyThread 保存
- AI: 将来のAI応答呼び出し前段に影響
- Docs: `docs/issues/README.md`

## 未決事項

なし

## 確認状況

- `TodayChatViewModel` から `MessageRepository.saveMessage` を呼び、保存済みMessageを `observeMessagesByLogDate` で画面状態へ反映する実装を追加済み
- Codex環境で `:app:testDebugUnitTest` の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
- 画面操作による手動確認は未実施
