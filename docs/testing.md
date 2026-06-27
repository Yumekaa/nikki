# Testing

## 目的

このドキュメントは、人生ログアプリ（仮）のテスト・検証方針を定義します。

このアプリでは、ユーザの生ログを失わないこと、日付区切りが正しいこと、返信不要時にAIを呼ばないことを特に重視します。

---

## 重点確認項目

### 生ログ保存

- ユーザ発言がRoomに保存される
- アプリ再起動後も保存済みMessageが表示される
- AI応答失敗時もユーザ発言が消えない
- 生ログ本文がタグや要約生成で上書きされない

### 朝4時区切り

- `2026-04-27 03:59 Asia/Tokyo` は `2026-04-26` 扱い
- `2026-04-27 04:00 Asia/Tokyo` は `2026-04-27` 扱い
- `createdAt: Instant`、`zoneId: ZoneId`、`dayBoundaryMinutes: Int` から `logDate: LocalDate` を計算する
- `logDateZoneId: String = "Asia/Tokyo"`、`dayBoundaryMinutes: Int = 240` をMVP既定値として扱う
- 端末の現在タイムゾーンに暗黙依存しない
- 履歴一覧が `logDate` でまとまる
- サマリー対象期間が `logDate` 基準になる

### 返信不要

- トグルONで送信したMessageは `replyRequested = false` になる
- トグルONではAIチャットAPIを呼ばない
- トグルONのMessageもタグ・要約対象に含まれる
- トグルOFFではAIチャットAPIを呼ぶ

### AI応答

- API Gateway / Lambda経由でAI応答を取得する
- AI応答は `role = assistant` のMessageとして保存される
- APIエラー時にリトライできる
- 二重送信や二重保存が起きない

### サマリー

- 朝4時以降に前日分が未生成なら生成対象になる
- 生成済みサマリーを重複生成しない
- サマリー本文とAIコメントが分けて保存される
- SummaryMetricがサマリーに紐づく

---

## Androidテスト方針

### Unit Test

優先してテストするもの:

- `logDate` 計算
- サマリー対象期間判定
- 返信不要時のAI呼び出し要否判定
- EntityとDomain Modelの変換
- DTOとDomain Modelの変換
- 4タブの選択と、履歴・サマリー詳細でのBack操作
- チャット送信時のユーザー発言・AI応答保存と、返信不要時のAIスキップ
- AI接続未設定時もユーザー発言が保存され、画面がError状態になること
- 単日タグ生成の既存候補範囲と、直近未生成タグ一括生成の対象日判定
- Today ViewModelへ固定Clockを注入した3:59・4:00のlogDate境界

### Room Test

確認するもの:

- DailyThreadの作成・取得
- Messageの保存・取得
- 日付別Message取得
- TagとMessageTagの保存
- SummaryとSummaryMetricの保存

### UI Test

初期は重要画面に絞ります。

- `NikkiAppContainer`をFake実装へ差し替え、実DB・実通信なしで`NikkiApp`を起動する
- 今日のチャット画面で入力できる
- 返信不要トグルを切り替えられる
- 履歴画面で過去日を開ける
- サマリー一覧から詳細へ遷移できる

---

## Backendテスト方針

### Unit Test

- Lambda handler
- PromptProfile選択
- AI APIレスポンスの変換
- エラー分類
- 出力JSONの検証
- DynamoDB repositoryの変換処理

### API Test

- `GET /health`
- `POST /ai/chat`
- `POST /ai/tags`
- `POST /ai/summaries`
- 共通エラー形式

### Infrastructure Test

- CDK synthが成功する
- API Gateway、Lambda、DynamoDBの定義が生成される
- Lambdaに必要なDynamoDB権限が付与されている

---

## 手動確認

MVPでは、以下を手動で確認します。

1. アプリを起動する
2. 今日のチャット画面で短文を送信する
3. 返信不要ONで短文を送信する
4. アプリを再起動する
5. 履歴画面で同じ内容が表示されることを確認する
6. AI応答ありのMessageが保存されることを確認する
7. AI応答失敗時にユーザ発言が残ることを確認する
8. サマリー生成対象が朝4時区切りになることを確認する

### 表示確認用データ

AndroidのDebugビルドでは、レイアウト確認をしやすくするために表示確認用データを投入してよい。表示確認用データはReleaseビルドでは投入しない。

表示確認用データには、複数日分の履歴、タグ生成済みのMessage、過去の日次サマリーなど、主要画面の見え方を確認できる最小限のデータを含める。

---

## 実装後チェック

コード変更後は、プロジェクトにコマンドが存在する場合に以下を実行します。

- Prettier formatting
- ESLint check
- Android unit tests
- Backend unit tests

コマンドや設定がまだ存在しない場合は、実行できなかった理由を報告します。

---

## 未決事項

- Androidの具体的なテストフレームワーク構成
- Backendの具体的なテストコマンド
- CIを導入するか
