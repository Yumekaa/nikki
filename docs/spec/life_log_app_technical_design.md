# 人生ログアプリ（仮）詳細設計書

## ■ このドキュメントの位置づけ

- `docs/spec/life_log_app_spec.md` は要求仕様書として扱う
- このドキュメントは、実装前に共有しておくべき主要な設計判断だけを扱う
- 用語定義は `docs/domain.md` を単一情報源とする
- レイヤー構成や責務分割は `docs/architecture.md` を単一情報源とする
- UI詳細は `docs/ui-guidelines.md` を単一情報源とする
- API詳細は `docs/api-contract.md` を単一情報源とする
- 実装順は `docs/issues/README.md` を単一情報源とする

---

## ■ 主要な設計判断

### 初期データ保存

- 初期実装ではAndroidアプリ内のRoomにデータを保存する
- 初期段階ではRoomをデータの正本として扱う
- ユーザ発言、AI応答、返信不要ログ、タグ、要約、サマリーは端末内に保存する
- オフラインでも過去ログを見られることを重視する

### 将来のDB保存

- 将来的にはAWS上のDynamoDBに保存・同期する
- DynamoDB追加後は、Roomを端末内キャッシュ兼オフライン保存として扱う
- 同期を見越して、主要データにはUUID、作成日時、更新日時、同期状態を持たせる
- 具体的な同期APIとDB構成は、同期実装時に `docs/api-contract.md` と `docs/architecture.md` に追記する

### AI応答

- AndroidアプリはAI APIを直接呼ばない
- AI応答はAPI Gateway / Lambda経由で呼び出す
- これにより、AI APIキーをAndroidアプリに埋め込まない
- 初期のAI応答ProviderはOpenAIとし、APIキーはSSM Parameter Storeの `SecureString` からLambdaが取得する
- API契約は `docs/api-contract.md` に集約する

### 返信不要

- 入力欄の横に「返信不要」トグルを置く
- 返信不要がOFFの場合、ユーザ発言を保存した後にAI応答を取得する
- 返信不要がONの場合、ユーザ発言のみ保存し、その場のAI応答は生成しない
- 返信不要ログも、後続のタグ付け・要約・サマリー生成対象には含める

### 日付区切り

- アプリ上の日付は日本時間の朝4時で切り替える
- `2026-04-27 03:59 Asia/Tokyo` のログは `2026-04-26` 扱い
- `2026-04-27 04:00 Asia/Tokyo` のログは `2026-04-27` 扱い
- このアプリ上の日記日付は `logDate` と呼ぶ
- 型としては、作成時刻を `createdAt: Instant`、日記日付を `logDate: LocalDate` として扱う
- `logDate: LocalDate` を計算したタイムゾーンは `logDateZoneId: String` として保存する
- 日付切り替え時刻は `dayBoundaryMinutes: Int` として保存する
- MVPでは `logDateZoneId: String = "Asia/Tokyo"`、`dayBoundaryMinutes: Int = 240` のみを使う
- `04:00:00.000` ちょうどは当日扱いにする

### サマリー生成

- 日次サマリーは、日本時間朝4時以降に前日分を生成対象にする
- 週次・月次サマリーは、対象期間が終了した後の朝4時以降に生成対象にする
- MVPの週次サマリーは月曜始まり・日曜終わりとし、対象週の日曜logDateが閉じる翌月曜4:00以降に生成対象にする
- MVPの月次サマリーはカレンダー月の1日始まり・月末終わりとし、対象月の最終logDateが閉じる翌月1日4:00以降に生成対象にする
- Androidでは朝4時ぴったりの実行は保証しない
- 実装上は「朝4時以降に未生成なら生成する」と考える
- MVPの実行トリガーは、アプリ起動時、対象画面表示時、WorkManager、手動生成を候補とする
- 将来的に自動生成が必要になった場合は、EventBridge Scheduler + Lambdaを候補とする

### AI人格

- AIの人格はプロンプトによって操作する
- チャット応答では、設定画面から組み込みの口調Profileを選択できる
- チャット応答では、設定画面からSystem Prompt本文を下書き編集し、保存ボタンで反映できる
- 選択中PromptProfile IDとSystem Prompt本文はAndroid端末内の軽量設定として保存し、`POST /ai/chat` の `promptProfileId` と `systemPrompt` に設定する
- Backendは `systemPrompt` を基本方針として使い、`promptProfileId` に応じた口調Instructionを追加する
- 未知の `promptProfileId` は既定の `chat-friendly-default` にフォールバックする
- プロンプト本文はユーザの意図で管理するため、現時点では詳細なプロンプト仕様書を持たない

---

## ■ 初期技術方針

### Android

- Kotlin
- Jetpack Compose
- Room
- WorkManager
- Retrofit
- 初期はDIライブラリを導入せず、手動DIで始める

### Backend

- TypeScript
- AWS Lambda
- API Gateway
- DynamoDB
- AWS CDK
- AI API呼び出し
- 将来的なRoom同期API

### AWS

- API GatewayでHTTP APIを公開する
- LambdaでAI API呼び出し、タグ生成、サマリー生成、同期APIを実装する
- DynamoDBを将来のサーバー側データ保存先とする
- OpenAI APIキーはSSM Parameter Storeの `SecureString` で扱う
- S3は将来、画像・音声・エクスポートなどが必要になった時点で追加する

---

## ■ データ設計の参照先

- 用語と概念: `docs/domain.md`
- Room Entityの実装方針: `docs/architecture.md`
- API DTO: `docs/api-contract.md`
- テスト観点: `docs/testing.md`

このドキュメントには、Room EntityやAPI JSONの詳細を重複して書かない。

---

## ■ 未決事項

- AWSアカウント、リージョン、デプロイ環境名
- サマリー生成をMVP内に含める範囲
