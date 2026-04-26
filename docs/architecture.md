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
  - AI API Proxy
  - Prompt Management
  - Future Sync API
  - Future Server DB
```

初期データの正本はAndroid端末内のRoomです。将来的にはBackendとAWS上のDBを追加し、Roomを端末内キャッシュ兼オフライン保存として扱います。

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
app/ui/theme
```

### Presentation Layer

責務:

- ViewModel
- UI状態の管理
- ユースケースの呼び出し
- エラーや読み込み状態の管理

Presentation Layerは、UIに必要な表示モデルを作ります。ただし、保存形式やAPIレスポンス形式をそのまま露出しません。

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
app/data/remote
app/data/remote/dto
app/data/mapper
```

---

## Backend レイヤー

Backendは、初期ではAI APIキーをAndroidアプリに持たせないための中継役として始めます。

### Controller

責務:

- HTTPリクエストを受ける
- 入力DTOのバリデーションを行う
- Serviceを呼び出す
- レスポンスDTOを返す

### Service

責務:

- AI API呼び出しの制御
- PromptProfileの選択
- 出力形式の整形
- エラーの分類

### Provider / Gateway

責務:

- OpenAIなど外部AI APIとの通信
- 外部API固有のリクエスト・レスポンス形式を閉じ込める

### Future Repository

将来のDB同期時に追加します。

責務:

- サーバーDBへの保存
- Androidとの同期API
- 同期状態、競合、削除状態の管理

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
- Data: MessageをRoomへ保存し、必要ならBackendへAI応答を要求する
- Backend: AI APIを呼び、応答を返す

### 日付別履歴

- Domain: `createdAt` から `logDate` を計算する
- Data: `logDate` ごとのDailyThreadとMessageを取得する
- Presentation: 表示用の時系列リストに変換する
- UI: 日付一覧とチャット履歴を表示する

### サマリー生成

- Domain: 対象期間と未生成状態を判定する
- Data: 対象期間のMessageを取得し、Backendへ生成要求を送る
- Backend: AI APIでSummary、AI Comment、Summary Metricを生成する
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

---

## 未決事項

- Androidプロジェクトの実際のパッケージ名
- HTTPクライアントにRetrofitとKtor Clientのどちらを使うか
- Backendの初期デプロイ先
- 将来DBにRDS PostgreSQL、Lightsail PostgreSQL、その他のどれを使うか
