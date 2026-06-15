# 032 チャット応答に過去コンテキストを追加する

## 目的

AIチャット応答で、当日の会話履歴だけでなく、直近サマリーと頻出タグも参照できるようにする。

## 背景

現在のチャット応答は、同一 `logDate` のMessageを全件Backendへ送っている。これにより当日内の会話文脈は引き継げるが、過去日や最近の傾向は参照できない。

このアプリでは、毎回初対面の相手と話しているような体験ではなく、過去のログやサマリーを踏まえて会話できることを重視する。ただし、毎回すべての過去ログを送るとコスト、遅延、ノイズが増えるため、過去データは圧縮済みコンテキストとして渡す。

長期Memoryやユーザープロフィールは将来機能とし、このイシューでは扱わない。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/testing.md`

## 対象範囲

- Androidでチャット送信時に過去コンテキストを取得する
- 同一 `logDate` のMessageは引き続き全件送る
- 直近3日分の日次サマリーを `context.recentDailySummaries` として送る
- 直近1件の週次サマリーを `context.recentWeeklySummaries` として送る
- 直近14日間の頻出タグ上位10件を `context.frequentTags` として送る
- Backendで `context` をOpenAIへのsystem promptまたは補助メッセージに反映する
- Unit Testを追加・更新する

## 対象外

- 長期Memoryの保存
- ユーザープロフィール生成・表示
- 他の日付の生Messageを送る処理
- サマリー生成ロジックの変更
- タグ生成ロジックの変更

## 実装タスク

- [x] Chat API DTOに `context` を追加する
- [x] Androidで直近3日分の日次サマリーを取得する
- [x] Androidで直近1件の週次サマリーを取得する
- [x] Androidで直近14日間の頻出タグ上位10件を取得する
- [x] `RemoteAiChatRepository` から `context` を送る
- [x] Backendで `context` を受け取り、OpenAIリクエストへ反映する
- [x] Android unit testを追加・更新する
- [x] Backend unit testを追加・更新する

## 受け入れ条件

- [x] チャット応答時、同一 `logDate` のMessageは全件送られる
- [x] チャット応答時、直近3日分の日次サマリーが最大3件送られる
- [x] チャット応答時、直近1件の週次サマリーが最大1件送られる
- [x] チャット応答時、直近14日間の頻出タグ上位10件が送られる
- [x] 他の日付の生Messageは送られない
- [x] 過去コンテキストが存在しない場合でもチャット応答できる
- [x] 既存のPromptProfileとSystem Promptが引き続き反映される

## 確認方法

1. Android unit testを実行する
2. Backend unit testを実行する
3. 過去サマリーとタグがある状態でチャット送信し、Backendリクエストに `context` が含まれることを確認する
4. 過去サマリーやタグがない状態でもチャット送信できることを確認する

## 影響範囲

- UI: なし
- Android: Chat Presentation / Summary Repository / Tag Repository / Remote Chat Repository
- Backend: `POST /ai/chat`
- DB: なし
- AI: チャット応答の文脈
- Docs: API契約、技術設計

## 未決事項

- `context` はOpenAIのsystem message内に内部情報として含める。過去の生Messageは送らず、サマリーと頻出タグだけを圧縮済み文脈として渡す。
