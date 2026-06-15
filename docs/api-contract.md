# API Contract

## 目的

このドキュメントは、AndroidアプリとBackendのAPI契約を定義します。

初期Backendは、AndroidアプリからAI APIキーを隠すためのAPI Gateway / Lambda中継として始めます。将来的にはDynamoDBを使った同期APIも追加します。

---

## 基本方針

- AndroidアプリはAI APIを直接呼ばない
- AndroidアプリはBackend APIを呼ぶ
- API GatewayはリクエストをLambdaへルーティングする
- LambdaはAI APIを呼び、Androidアプリ向けのレスポンスに変換する
- API DTOはDomain Modelとは分ける
- エラー形式は共通化する

---

## 共通

### 日時形式

日時はISO 8601の文字列で扱います。

例:

```json
"2026-04-26T22:30:00+09:00"
```

### ID

主要データはUUIDを使います。

Android側で先にUUIDを生成し、将来の同期でも同じIDを使えるようにします。

### エラー形式

```json
{
  "error": {
    "code": "AI_TIMEOUT",
    "message": "AI response timed out.",
    "retryable": true
  }
}
```

`message` は開発者向けの簡潔な説明です。ユーザに表示する文言はAndroid側で別途変換します。

---

## POST /ai/chat

AIチャット応答を生成します。

### Request

```json
{
  "requestId": "uuid",
  "dailyThreadId": "uuid",
  "logDate": "2026-04-26",
  "timezone": "Asia/Tokyo",
  "promptProfileId": "chat-friendly-default",
  "systemPrompt": "あなたは人生ログアプリ nikki の会話相手です。...",
  "messages": [
    {
      "id": "uuid",
      "role": "user",
      "text": "今日飲んだフラペチーノが美味しかった",
      "createdAt": "2026-04-26T22:30:00+09:00"
    }
  ]
}
```

### Response

```json
{
  "message": {
    "id": "uuid",
    "role": "assistant",
    "text": "それはいい日だね。どんな味だった？",
    "createdAt": "2026-04-26T22:30:05+09:00"
  }
}
```

### 仕様

- 返信不要のMessageではこのAPIを呼ばない
- Android側はユーザ発言をRoomに保存してからこのAPIを呼ぶ
- API失敗時も保存済みのユーザ発言は消さない
- リトライ時に二重保存しないよう、Android側でMessage IDを管理する
- `promptProfileId` は選択中のチャット用PromptProfile IDを送る
- `systemPrompt` は設定画面で編集されたAI応答の基本方針を送る
- Backendは `systemPrompt` に `promptProfileId` 由来の口調Instructionを加えてOpenAIへ渡す
- Backendは未知の `promptProfileId` を受け取った場合、`chat-friendly-default` として扱う

---

## POST /ai/tags

対象Messageからタグを生成します。

### Request

```json
{
  "requestId": "uuid",
  "dailyThreadId": "uuid",
  "logDate": "2026-04-26",
  "messages": [
    {
      "id": "uuid",
      "role": "user",
      "text": "今日飲んだフラペチーノが美味しかった",
      "createdAt": "2026-04-26T22:30:00+09:00"
    }
  ],
  "promptProfileId": "tag-default"
}
```

### Response

```json
{
  "tags": [
    {
      "name": "#おいしい発見",
      "normalizedName": "おいしい発見",
      "messageIds": ["uuid"],
      "confidence": 0.86
    }
  ]
}
```

---

## POST /ai/summaries

日次・週次・月次サマリーを生成します。

### Request

```json
{
  "requestId": "uuid",
  "summaryType": "daily",
  "periodStartDate": "2026-04-26",
  "periodEndDate": "2026-04-26",
  "timezone": "Asia/Tokyo",
  "promptProfileId": "summary-friendly-default",
  "messages": [
    {
      "id": "uuid",
      "role": "user",
      "text": "今日飲んだフラペチーノが美味しかった",
      "createdAt": "2026-04-26T22:30:00+09:00"
    }
  ],
  "tags": [
    {
      "name": "#おいしい発見",
      "messageIds": ["uuid"]
    }
  ]
}
```

### Response

```json
{
  "summary": {
    "title": "フラペチーノが美味しかった日",
    "body": "今日は飲んだフラペチーノが美味しく、ちょっと気分が上がる出来事として残った日だった。",
    "aiComment": "こういう小さい当たりの日、ちゃんとログに残しておきたいね。",
    "metrics": [
      {
        "metricType": "tag_count",
        "label": "#おいしい発見",
        "value": 1,
        "rank": 1
      }
    ],
    "generatedAt": "2026-04-27T04:10:00+09:00"
  }
}
```

---

## GET /health

Backend APIのヘルスチェックです。

### Response

```json
{
  "status": "ok"
}
```

---

## 将来: POST /sync/push

Room内の未同期データをDynamoDBへ送ります。

詳細は同期実装時に決めます。

---

## 将来: GET /sync/pull

DynamoDB側の更新データをAndroidへ取得します。

詳細は同期実装時に決めます。

---

## 未決事項

- 認証なし初期構成でBackendをどこまで公開するか
- AI APIのタイムアウト秒数
- レート制限

## 初期APIエラーコード

HTTPステータスコードは標準の意味に従います。アプリ独自の `code` は、Android側が分岐に使う必要があるものだけ定義します。

- `INVALID_REQUEST`
- `AI_TIMEOUT`
- `AI_PROVIDER_ERROR`
- `INTERNAL_ERROR`
