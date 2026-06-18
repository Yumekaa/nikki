# Domain

## 目的

このドキュメントは、人生ログアプリ（仮）で使うドメイン用語を定義します。

実装では、ここで定義した言葉と意味を優先します。似た意味の別名を増やすと仕様がぶれやすいため、新しい概念が必要になった場合は先にこのドキュメントを更新します。

---

## 基本思想

このアプリは、日記をきれいに書くためのアプリではなく、AIとの会話や短いメモを「人生のネタ帳」として残すアプリです。

データは大きく2つの層に分けます。

- 一次ログ層
  - ユーザが入力した生の文章
  - AIとの対話ログ
  - 感情や違和感をそのまま残したもの

- 解釈・エンタメ層
  - AI応答
  - タグ
  - 要約
  - AIコメント
  - ハイライト
  - 日次・週次・月次サマリー

一次ログは原則として変更しません。解釈・エンタメ層は後から再生成・再編集できるものとして扱います。

---

## 用語

### 生ログ

ユーザが入力した一次情報です。

誤字、荒い感情、短文、独白、愚痴、出来事の断片もそのまま価値があるものとして保存します。タグや要約を付ける場合も、生ログ自体は変更しません。

### Message

チャット画面に表示される1つの発言単位です。

ユーザ発言、AI応答、将来のシステムメッセージを同じMessageとして扱います。

主要な属性:

- `id`
- `dailyThreadId`
- `role`
- `text`
- `replyRequested`
- `source`
- `occurredAt`
- `createdAt`
- `updatedAt`
- `syncStatus`

### Role

Messageの発言者を表します。

- `user`: ユーザの入力
- `assistant`: AI応答
- `system`: アプリ内部のシステムメッセージ

### Reply Requested

ユーザ入力に対して、その場でAI応答を求めるかどうかを表します。

- `true`: AI応答をバックエンド経由で取得する
- `false`: 返信不要。ユーザ発言のみ保存し、AI応答は生成しない

返信不要のMessageも、後続のタグ付け・要約・サマリー生成の対象には含めます。

### DailyThread

1つの `logDate` に属するチャット履歴のまとまりです。

ユーザは日付ごとにDailyThreadを開き、その日のユーザ発言・AI応答・返信不要ログを時系列で見返します。

### Log Date

アプリ上の日記日付です。

実際の作成日時ではなく、日本時間の朝4時区切りで計算します。

型と保存方針:

- `createdAt: Instant`: 世界共通の作成時刻
- `logDate: LocalDate`: アプリ上の日記日付
- `logDateZoneId: String`: `logDate: LocalDate` を計算したタイムゾーンID
- `dayBoundaryMinutes: Int`: 日付切り替え時刻を0時からの分数で表した値

MVPでは日本のみを対象とし、`logDateZoneId: String = "Asia/Tokyo"`、`dayBoundaryMinutes: Int = 240` とします。`04:00:00.000` ちょうどは当日扱いにします。

将来ユーザ設定でタイムゾーンや日付切り替え時刻を変更できるようにする場合も、保存済みの `logDate: LocalDate` は原則として再計算しません。

例:

- `2026-04-27 03:30 Asia/Tokyo` は `2026-04-26`
- `2026-04-27 04:00 Asia/Tokyo` は `2026-04-27`

### Created At

データが作成された実時刻です。

タイムゾーン付きのISO 8601形式で扱うことを基本とします。

### Occurred At

ログの発生時刻です。

通常は `createdAt` と同じですが、将来「過去の出来事を後から記録する」機能を追加する場合に区別できるようにします。

### Source

ログの入力元です。

初期は `android` のみを想定します。将来的にSlack、Discord、Webなどの入力元が増える可能性があります。

### Tag

Messageや期間サマリーに付与される分類ラベルです。

初期はAI生成タグを中心に扱います。タグは生ログとは別データとして保存します。

タグは、あとで履歴やサマリーを見返すための楽しい手がかりです。一方で、似た意味のタグが増えすぎると振り返りづらくなるため、タグ生成では既存タグの再利用を優先します。

タグ生成の基本方針:

- 既存タグで表現できる場合は、なるべく既存タグを使う
- ただし、既存タグであっても汎用すぎるタグは無理に使わない
- 新規タグは、その日のログに既存タグでは拾えない新しい観点がある場合だけ作る
- 1回のタグ生成で返すタグは最大5個を目安にする
- 1回のタグ生成で新しく作るタグは最大3個までにする
- 同じ意味のタグや表記ゆれを増やさない
- 一時的すぎる単語より、あとで探す手がかりになる粒度を優先する
- 本文に出てきた具体物、出来事、場所、感情、困りごと、成果、面白い固有語を優先する
- `#ログ`、`#日記`、`#記録`、`#メモ`、`#今日`、`#雑記`、`#感想`、`#出来事` のような、後から探す手がかりになりにくい汎用タグは生成しない

例:

- `#おいしい発見`
- `#カフェ記録`
- `#気分上がった`
- `#日常の小ネタ`
- `#カメムシ`
- `#未完了タスク`

### Summary

一定期間のログをAIがまとめたものです。

種類:

- `daily`: 日次サマリー
- `weekly`: 週次サマリー
- `monthly`: 月次サマリー

Summaryには、本文、AIコメント、生成時刻、生成に使ったPromptProfileなどを保存します。

日次サマリーは、ユーザが毎日読む主役というより、週次・月次サマリーの材料になる軽い切り取りとして扱います。

週次サマリーは、1週間のテーマ、感情推移、出来事、よく出た単語、AIが見つけたパターンなどを扱います。

月次サマリーは、1か月を人生の章として読み返すために、今月のテーマ、主人公イベント、成長ログ、名言・迷言、前月からの変化などを扱います。

MVPの週次サマリーは、月曜始まり・日曜終わりの7日間を対象にします。

MVPの月次サマリーは、カレンダー月の1日始まり・月末終わりを対象にします。

### Summary Metric

Summaryに紐づく集計値です。

数値、割合、ランキング、推移として扱えるものをSummary Metricにします。

例:

- タグ出現回数
- よく出てくる人物
- 感情傾向
- 印象に残った出来事ランキング

### Summary Highlight

Summaryに紐づく、読んで面白い切り抜きやAIの解釈です。

Summary Metricが数値やランキングを扱うのに対して、Summary Highlightは数値化しづらい意味のある項目を扱います。

例:

- 今日の印象的な発言
- 行動ログ
- AIが見つけた変化
- 今週の出来事
- AIが見つけたパターン
- 今月の主人公イベント
- 成長ログ
- 今月の名言・迷言

Summary Highlightは、可能であれば元になったMessage IDを保持し、ユーザが一次ログへ戻れるようにします。

### AI Comment

サマリーに対してAIが付ける一言コメントです。

要約本文とは分けて保存します。初期はフレンドリーで軽い感想程度とし、後からPromptProfileで調整できるようにします。

### Prompt Profile

AI人格や生成方針を表す設定です。

チャット応答、タグ生成、サマリー生成などのAI処理は、PromptProfileを参照して実行します。

初期はチャット応答用の口調Profileを複数用意し、ユーザが設定画面から選択できるようにします。

AI応答の基本方針であるSystem Prompt本文は、設定画面からユーザが編集できます。口調Profileは基本方針を置き換えるものではなく、返答の温度だけを補正します。System Prompt本文は下書きとして編集し、保存ボタンを押した時点で次回以降のAI応答へ反映します。

選択中のPromptProfile IDとSystem Prompt本文は端末内の軽量設定として保存し、AI呼び出し時にBackendへ渡します。

### Sync Status

Room内のデータがサーバーDBと同期済みかどうかを表します。

初期はRoomが正本なので、同期機能がなくても値だけ持てる設計にします。

候補:

- `local_only`: ローカルのみ
- `pending`: 同期待ち
- `synced`: 同期済み
- `failed`: 同期失敗

### Owner ID

データの所有者を表すIDです。

MVPでは認証を実装しないため、`ownerId: String = "local"` を使います。将来DynamoDB同期やWeb対応を行うときに、認証ユーザIDなどへ移行できるようにします。

### Deleted At

論理削除された時刻です。

型としては `deletedAt: Instant?` を表し、Room保存時は `deletedAtEpochMillis: Long?` として扱います。将来DynamoDB同期を行うときに、端末間で削除を伝搬するための情報として使います。

---

## 共有ドメイン値

実装では、以下の値を共有ドメイン値として扱います。Android、Backend、API契約、DB保存形式で同じ意味を持つため、文字列や数値を各所に直書きしません。

### 配置方針

- Android側のドメイン値は `app.lifelog.nikki.domain.model` に置く
- Android側のAPI/DB文字列との変換は `app.lifelog.nikki.data.mapper` に置く
- Backend側のドメイン値は `backend/src/domain` に置く
- Backend側のAPI DTOとの変換はDTOまたはmapperで扱う
- ドメイン値をUI層、API DTO、Room Entityに直接散らばらせない

### Message Role

- `user`
- `assistant`
- `system`

### Summary Type

- `daily`
- `weekly`
- `monthly`

### Sync Status

- `local_only`
- `pending`
- `synced`
- `failed`

### Source

- `android`

将来候補:

- `web`
- `slack`
- `discord`

### Metric Type

- `tag_count`
- `person_count`
- `emotion_count`
- `episode_score`

### 日付・時刻

- 標準タイムゾーン: `Asia/Tokyo`
- 日付切り替え時刻: `04:00`
- 日付切り替え時刻の保存値: `dayBoundaryMinutes = 240`
- `logDate` 計算タイムゾーンの保存値: `logDateZoneId = "Asia/Tokyo"`

### PromptProfile ID

- 標準チャット応答: `chat-friendly-default`
- 静かな聞き役チャット応答: `chat-calm-listener`
- 軽く楽しいチャット応答: `chat-playful-spark`
- タグ生成: `tag-default`
- サマリー生成: `summary-friendly-default`

### API Error Code

HTTPステータスコードは標準の意味に従います。アプリ独自のAPIエラーコードは、Android側が分岐に使う必要があるものだけ定義します。

初期は以下の4種のみ定義します。DB、認証、同期などのエラーコードは、対象機能を実装する時点で追加します。

- `AI_TIMEOUT`
- `AI_PROVIDER_ERROR`
- `INVALID_REQUEST`
- `INTERNAL_ERROR`

---

## 命名方針

- 日付ごとのまとまりは `DailyThread` と呼ぶ
- チャットの1発言は `Message` と呼ぶ
- アプリ上の日記日付は `logDate` と呼ぶ
- ユーザの生入力は「生ログ」と呼ぶ
- AI人格設定は `PromptProfile` と呼ぶ
- 要約とAIコメントは分けて扱う

避けたい名前:

- `Entry`
- `Diary`
- `Chat`
- `Log`

これらは意味が広くなりやすいため、必要な場合は具体的な名前にします。
