# Architecture

## 目的

このドキュメントは、人生ログアプリ（仮）の実装構造と責務分割を定義します。

実装時は、まずこのドキュメントのレイヤー構成に従います。新しい責務が必要になった場合は、既存レイヤーに自然に置けるか確認し、置けない場合は先にこのドキュメントを更新します。

---

## 全体構成

初期はAndroidアプリを中心に実装します。

```text
Android App
  - UI
  - Domain
  - Data
  - Room
  - Backend API Client

Backend
  - API Gateway
  - Lambda Handlers
  - AI API Proxy
  - Prompt Management
  - Future Sync API
  - DynamoDB
```

初期データの正本はAndroid端末内のRoomです。BackendはAPI Gateway / Lambda / DynamoDBの土台を先に用意し、初期はAI APIキーをAndroidアプリへ持たせないための境界として扱います。将来的にはDynamoDBをサーバー側の正本にし、Roomを端末内キャッシュ兼オフライン保存として扱います。

---

## Android レイヤー

### UI Layer

責務:

- Jetpack Composeによる画面表示
- ユーザ操作の受け取り
- ViewModelへのイベント通知
- 表示状態に応じたUI切り替え

UI Layerで避けること:

- RoomやAPIを直接呼ぶ
- 日付計算や集計などのドメインロジックを持つ
- AIリクエスト用のJSONを直接組み立てる
- DB Entityをそのまま画面全体に広げる

想定パッケージ:

```text
app/ui
app/ui/screen
app/ui/component
app/ui/format
app/ui/preview
app/ui/theme
```

Compose画面は、変更理由に応じて次の単位へ分けます。

- `Route`: ViewModelの取得、Lifecycle-awareなStateFlow購読、イベント転送
- `Screen`: UI Stateとイベントを引数で受け取るStatelessな画面構成
- 機能内component: 一覧、詳細、入力、生成操作など、画面固有の大きな表示単位
- `ui/component`: 複数機能で同じ意味と変更理由を持つ共通表示
- `ui/format`: 日付など表示専用の変換
- `ui/preview`: ViewModelや実データへ依存しない固定Previewデータ

`Route`以外のComposableは、可能な限りViewModelを直接参照せず、PreviewとUI Testへ固定状態を渡せる形にします。StateFlowはRouteで`collectAsStateWithLifecycle()`を使って購読します。

### Android Composition Rootと画面遷移

- `DefaultNikkiAppContainer`を本番Composition Rootとし、Room、Remote Repository、UseCase、ViewModel Factoryの生成を集約する
- `MainActivity`はContainerの生成、Debugデータ準備、Themeと`NikkiApp`の起動だけを担当する
- `NikkiAppContainer`を差し替え口とし、UIテストではFake依存を返すContainerを利用できるようにする
- `NikkiAppState`は4タブの選択状態とBack操作の判断を担当する
- 履歴・サマリーの詳細データは各ViewModelが所有し、`NikkiAppState`は詳細を閉じる操作だけをViewModelへ委譲する
- 4タブと一覧・詳細の規模では、DIフレームワークとNavigationライブラリを追加せず、明示的な手動DIと状態遷移を維持する

### Presentation Layer

責務:

- ViewModel
- UI状態の管理
- ユースケースの呼び出し
- エラーや読み込み状態の管理

Presentation Layerは、UIに必要な表示モデルを作ります。ただし、保存形式やAPIレスポンス形式をそのまま露出しません。

非同期操作は、複数のBooleanではなく共通の`OperationState`で表現します。

- `Idle`
- `Loading`
- `Success`
- `Error`

チャット送信とAI応答保存、単日タグ生成、直近未生成タグの一括生成はDomain UseCaseが担当します。ViewModelは入力を受け取り、UseCaseの結果を`OperationState`へ変換することに集中します。

想定パッケージ:

```text
app/presentation
app/presentation/chat
app/presentation/history
app/presentation/summary
app/presentation/settings
```

### Domain Layer

責務:

- ドメインモデル
- ユースケース
- ドメインルール
- 朝4時区切りの `logDate` 計算
- 返信不要時にAI応答を呼ばない判断
- サマリー生成対象期間の判定

Domain Layerは、Android SDK、Room、HTTPクライアントに依存しない形を目指します。

想定パッケージ:

```text
app/domain/model
app/domain/usecase
app/domain/service
```

### Data Layer

責務:

- Repository実装
- Room DAOの呼び出し
- Backend API Clientの呼び出し
- EntityとDomain Modelの変換
- DTOとDomain Modelの変換
- 同期状態の管理

Data Layerは、外部仕様とアプリ内部仕様の境界です。

想定パッケージ:

```text
app/data/repository
app/data/local
app/data/local/entity
app/data/local/dao
app/data/local/converter
app/data/remote
app/data/remote/dto
app/data/mapper
```

---

## Backend レイヤー

Backendは、初期ではAI APIキーをAndroidアプリに持たせないためのLambda中継として始めます。常駐サーバーではなく、API GatewayからLambda handlerを呼び出す構成にします。

ローカル開発ツールチェーンはNode.js 22 LTS / pnpm / Voltaで固定します。Lambda runtimeも初期実装では `nodejs22.x` を使い、ローカルとAWS上の実行環境を揃えます。

### API Gateway

責務:

- HTTPリクエストを受ける
- パスとHTTPメソッドをLambda handlerへルーティングする
- 将来的な認証やレート制限の入口になる

### Lambda Handler

責務:

- API Gatewayのイベントを受ける
- 入力DTOのバリデーションを行う
- Serviceを呼び出す
- HTTPレスポンスを返す

想定配置:

```text
backend/src/handlers
```

### Service

責務:

- AI API呼び出しの制御
- PromptProfileの選択
- 出力形式の整形
- エラーの分類

想定配置:

```text
backend/src/services
```

### Provider / Gateway

責務:

- OpenAIなど外部AI APIとの通信
- 外部API固有のリクエスト・レスポンス形式を閉じ込める
- OpenAI APIキーはSSM Parameter Storeの `SecureString` から取得し、Androidアプリやコードへ埋め込まない

想定配置:

```text
backend/src/providers
```

### Repository

将来のDynamoDB保存・同期時に追加します。

責務:

- DynamoDBへの保存
- Androidとの同期API
- 同期状態、競合、削除状態の管理

想定配置:

```text
backend/src/repositories
```

### CDK Stack

責務:

- API Gatewayを定義する
- Lambdaを定義する
- DynamoDBテーブルを定義する
- Lambdaに必要な権限を付与する
- デプロイ時に作成されるAWSリソースの詳細は `docs/deployment.md` に集約する

想定配置:

```text
backend/src/stacks
backend/src/app.ts
```

---

## 依存方向

Androidの依存方向:

```text
UI -> Presentation -> Domain
Presentation -> Domain
Data -> Domain
Presentation -> Data interfaces
Data -> Room / Remote API
```

重要な方針:

- DomainはUI、Room、HTTP、Backend DTOに依存しない
- UIはRepository実装やDAOを直接知らない
- API DTOをUIまで持ち込まない
- Room EntityをDomain Modelとして使い回さない

---

## データモデルの境界

### Entity

Room保存用の型です。

DBカラム、インデックス、リレーションの都合を含みます。UIやDomainに直接露出しません。

### Domain Model

アプリ内部の仕様を表す型です。

ユースケースやドメインロジックはDomain Modelを使います。

### DTO

Backend APIとの通信に使う型です。

外部API契約に従うための型であり、Domain Modelとは分けます。

### UI State

画面表示のための型です。

ロード中、エラー、空状態、入力状態など、UI固有の状態を含みます。

---

## 主要機能の責務分割

### チャット送信

- UI: 入力内容と返信不要トグルを受け取る
- Presentation: 入力状態を検証し、送信ユースケースを呼ぶ
- Domain: 返信あり/返信不要の挙動を判断する
- Data: MessageをRoomへ保存し、必要ならAPI GatewayへAI応答を要求する
- API Gateway: リクエストをLambdaへルーティングする
- Lambda: AI APIを呼び、応答を返す

### 日付別履歴

- Domain: `createdAt` から `logDate` を計算する
- Data: `logDate` ごとのDailyThreadとMessageを取得する
- Presentation: 表示用の時系列リストに変換する
- UI: 日付一覧とチャット履歴を表示する

### サマリー生成

- Domain: 対象期間と未生成状態を判定する
- Data: 対象期間のMessageを取得し、API Gatewayへ生成要求を送る
- Lambda: AI APIでSummary、AI Comment、Summary Metricを生成する
- Data: 生成結果をRoomへ保存する
- UI: サマリー一覧・詳細を表示する

---

## 設定値の扱い

仕様上意味を持つ値は定数化します。

例:

- 日付切り替え時刻: `04:00`
- タイムゾーン: `Asia/Tokyo`
- Message Role
- Summary Type
- Sync Status
- API path
- PromptProfile ID

同じ値を複数箇所に文字列直書きしません。

### Androidの軽量設定

Roomの正本データではない端末内設定は、Data LayerのRepositoryでAndroidの保存APIを隠蔽します。

初期のPromptProfile選択値とチャット応答用System Prompt本文は `SharedPreferences` に保存します。UIやPresentation Layerは `PromptProfileRepository` を通して選択中IDと保存済みSystem Prompt本文を読み書きし、保存方式を直接知りません。設定画面で編集中のSystem Prompt本文はUI Stateの下書きとして持ち、保存ボタンを押すまでAI呼び出しには使いません。

---

## 未決事項

- AWSアカウント、リージョン、デプロイ環境名
