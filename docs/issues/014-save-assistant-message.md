# 014 AI応答をMessageとしてRoomに保存する

## 目的

Backendの `POST /ai/chat` から返ったassistant応答を、RoomのMessageとして保存し、今日のチャット画面に表示できるようにする。

## 背景

ユーザ発言は先にRoomへ保存される。AI応答も同じMessageとして保存することで、アプリ再起動後や履歴画面でも会話として見返せる。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- `AiChatRepository` の成功結果をassistant Messageへ変換する
- assistant Messageを、ユーザ発言と同じ `dailyThreadId` / `logDate` でRoomに保存する
- 保存後、既存のFlow経由で今日のチャット画面と履歴画面に表示される状態にする

## 対象外

- AIエラーのUI表示やリトライ
- AI応答中のローディング表示
- OpenAIなど外部AI APIの実装
- 二重送信防止の本格実装

## 実装タスク

- [x] AI応答成功時にassistant Messageを作成する
- [x] assistant MessageをRoomへ保存する
- [x] AI応答失敗時はユーザ発言保存済み状態を維持する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] AI応答成功時、`role = assistant` のMessageがRoomに保存される
- [x] assistant Messageは、直前のユーザ発言と同じ `dailyThreadId` / `logDate` で保存される
- [x] assistant Messageは今日のチャット画面に表示できる
- [x] assistant Messageは履歴画面にも表示できる
- [x] AI応答失敗時も保存済みユーザ発言は消えない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: 既存Flow経由でassistant吹き出しが表示される
- Android: TodayChatViewModel
- Backend: なし
- DB: 既存Messageテーブルにassistant行が追加される
- AI: 応答保存のみ
- Docs: イシューとロードマップ

## 未決事項

- AI応答の失敗表示、リトライ、二重保存防止は後続イシューで扱う。
