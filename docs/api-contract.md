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
  ],
  "context": {
    "recentDailySummaries": [
      {
        "periodStartDate": "2026-04-25",
        "periodEndDate": "2026-04-25",
        "aiComment": "地味だけど、後から効いてくる整備の日でした。"
      }
    ],
    "recentWeeklySummaries": [
      {
        "periodStartDate": "2026-04-20",
        "periodEndDate": "2026-04-26",
        "aiComment": "作る話になると文章が少し元気になる週でした。"
      }
    ],
    "frequentTags": [
      {
        "name": "#個人開発",
        "usageCount": 8
      }
    ]
  }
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
- `messages` には、同一 `logDate` のMessageを全件、`createdAt` 昇順で送る
- `context.recentDailySummaries` には、直近3日分の日次サマリーを最大3件送る
- `context.recentWeeklySummaries` には、直近1件の週次サマリーを最大1件送る
- `context.frequentTags` には、直近14日間の頻出タグ上位10件を送る
- `context` は、過去の生Messageを大量に送らず、AI応答の初対面感を減らすための圧縮済み文脈として扱う
- `message.text` はMarkdownを含んでよい。ただしAIに使わせる記法は、箇条書き、引用、太字、段落・改行までに絞る
- 見出し、表、画像、リンク、コードブロック、タスクリスト、インラインHTMLは使わせない
- 長期Memoryやユーザープロフィールは、このAPI契約にはまだ含めない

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
  "existingTags": [
    {
      "name": "#おいしい発見",
      "normalizedName": "おいしい発見",
      "usageCount": 12,
      "lastUsedLogDate": "2026-04-20"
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

### 仕様

- タグの目的は、週次・月次サマリーで「どの時期に何の話をしていたか」を集計することなので、他日と重複しやすい再利用可能なトピックタグを返す
- タグはトピックタグ（単層・中粒度の名詞）か、安定した少数の感情カテゴリ（`#楽しい`、`#不安`、`#疲れ`、`#怒り`、`#達成感`、`#悲しみ`、`#安心`、`#期待`）のいずれかにする
- Backendは、`existingTags` で表現できる話題は必ず既存タグを再利用する（再利用を最優先する）
- 新規タグは、既存タグでは全く表現できない新しい話題のときだけ返す。できるだけ少なくする
- 一時的なフレーズや独自の言い回し（例: `#開発の区切りがつかない`、`#楽しすぎて寝れない`、`#ゴタゴタ`）は返さず、再利用できるトピック・感情タグへ言い換える
- 感情は上記の許容カテゴリに丸め、独自の感情表現を作らない
- 1回のレスポンスで返すタグは最大5個を目安にする
- 1回のレスポンスで新規作成相当のタグは最大3個までにする
- 同じ意味のタグや表記ゆれを複数返さない
- Backendは、`#ログ`、`#日記`、`#記録`、`#メモ`、`#今日`、`#雑記`、`#感想`、`#出来事` のような汎用タグを返さない
- Backendは、AIが汎用タグを返した場合、Androidへ返す前に除外してよい
- Backendは、タグ生成プロンプトに、粒度・既存再利用・感情の丸め込みを安定させるためのFew-shot例（架空化した入力messages→出力tags JSONのペア）を含める
- Backendは、タグ生成の検証用にAI生返答と正規化後タグを構造化ログへ出力する
- Androidは、タグ生成時に過去の頻出トピックタグを `existingTags` として渡す（取得範囲は集計に十分な広さにする）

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
  ],
  "context": {
    "previousSummaries": [
      {
        "summaryType": "daily",
        "periodStartDate": "2026-04-25",
        "periodEndDate": "2026-04-25",
        "aiComment": "地味だけど、後から効いてくる整備の日でした。"
      }
    ]
  }
}
```

### Response

```json
{
  "summary": {
    "aiComment": "こういう小さい当たりの日、ちゃんとログに残しておきたいね。",
    "metrics": [
      {
        "metricType": "tag_count",
        "label": "#おいしい発見",
        "value": 1,
        "rank": 1
      }
    ],
    "sections": [
      {
        "sectionType": "memorable_quote",
        "title": "今日の印象的な発言",
        "body": "「まず動くところまで持っていこう」",
        "sourceMessageIds": ["uuid"],
        "rank": 1
      }
    ],
    "generatedAt": "2026-04-27T04:10:00+09:00"
  }
}
```

### 仕様

- `metrics` は、数値、割合、ランキング、推移として扱える集計値を返す
- `tag_count` は週次・月次ではAndroid側がRoomのタグ紐付けから上位5件を確定集計して保存する。AIレスポンスの `tag_count` には依存しない
- `sections` は、印象的な発言、行動ログ、AIが見つけたパターン、名言・迷言など、読んで面白い切り抜きを返す
- 日次・週次・月次で、返す `metrics` と `sections` の重点は変えてよい
- `aiComment` と `sections[].body` はMarkdownを含んでよい。ただしAIに使わせる記法は、箇条書き、引用、太字、段落・改行までに絞る
- 見出し、表、画像、リンク、コードブロック、タスクリスト、インラインHTMLは使わせない
- Androidは `sections` を `summary_sections` に保存する
- 日次・週次・月次サマリーの生成セクションと抽出ルールは `docs/spec/summary_generation_format.md` に従う
- `context.previousSummaries` には、直近の同種サマリーを入れる
- Androidは、日次は直近1件、週次は直近2件、月次は直近3件の同種サマリーを送る
- Androidの一括生成対象は、日次は直近5日、週次は直近4週、月次は直近3か月を上限にする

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
