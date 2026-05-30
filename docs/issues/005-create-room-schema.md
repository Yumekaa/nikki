# 005 Roomスキーマを作成する

## 目的

Androidアプリ内で人生ログを保存できるようにするため、RoomのEntity、DAO、Database、TypeConverterの土台を作成する。

このイシューでは、DailyThread、Message、Tag、Summaryなど、MVPで必要になるローカル保存スキーマを定義する。Repositoryや画面からの保存処理は対象外とする。

## 背景

初期実装ではRoomをデータの正本として扱う。ユーザ発言、AI応答、返信不要ログ、タグ、サマリーは端末内に保存し、オフラインでも過去ログを見られることを重視する。

将来的にはDynamoDBと同期するため、主要データにはUUID、作成日時、更新日時、同期状態を持たせる。

004で決める `createdAt: Instant`、`logDate: LocalDate`、`logDateZoneId: String`、`dayBoundaryMinutes: Int` の方針をRoomスキーマにも反映する。

Roomの物理構造をDynamoDBの物理キー設計に合わせる必要はない。ただし、将来DynamoDBへ同期しやすいように、主要Entityには `ownerId: String` と `deletedAtEpochMillis: Long?` を持たせる。MVPでは認証がないため、`ownerId: String = "local"` として扱う。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/domain.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/code-guidelines.md`

## 対象範囲

- Room依存関係をAndroidプロジェクトへ追加する
- Room Databaseを作成する
- Room TypeConverterを作成する
- DailyThread Entity / DAOを作成する
- Message Entity / DAOを作成する
- Tag Entity / DAOを作成する
- MessageTag Entity / DAOを作成する
- Summary Entity / DAOを作成する
- SummaryMetric Entity / DAOを作成する
- EntityとDAOの最小限のUnit Testを追加する
- Roomスキーマのexport方針を決める

## 対象外

- Repository実装
- ViewModel実装
- UI実装
- チャット入力の保存処理
- AI応答の保存処理
- タグ生成処理
- サマリー生成処理
- Backend連携
- Room同期API
- マイグレーション実装
- リモートGit操作・履歴改変

## 実装タスク

- [x] Room / KSPの依存関係を追加する
- [x] `NikkiDatabase` を作成する
- [x] Room TypeConverterを作成する
- [x] `DailyThreadEntity` を作成する
- [x] `MessageEntity` を作成する
- [x] `TagEntity` を作成する
- [x] `MessageTagEntity` を作成する
- [x] `SummaryEntity` を作成する
- [x] `SummaryMetricEntity` を作成する
- [x] 各Entityに必要なIndexとForeignKeyを設定する
- [x] 各Entityに対応するDAOを作成する
- [x] 主要Entityに `ownerId: String` を追加する
- [x] 主要Entityに `deletedAtEpochMillis: Long?` を追加する
- [x] `MessageEntity` に日付範囲検索用の `logDate: String`、`logDateZoneId: String`、`dayBoundaryMinutes: Int` を追加する
- [x] in-memory Roomを使ったUnit Testを追加する
- [x] Androidのテストを実行できる状態にする
- [x] 必要に応じて、実際のRoom配置を `docs/architecture.md` と一致させる

## 受け入れ条件

- [x] AndroidプロジェクトにRoom依存関係が追加されている
- [x] `NikkiDatabase` が定義されている
- [x] `DailyThreadEntity` が定義されている
- [x] `MessageEntity` が定義されている
- [x] `TagEntity` が定義されている
- [x] `MessageTagEntity` が定義されている
- [x] `SummaryEntity` が定義されている
- [x] `SummaryMetricEntity` が定義されている
- [x] `createdAt: Instant` 相当の値をRoomに保存できる
- [x] `updatedAt: Instant` 相当の値をRoomに保存できる
- [x] `logDate: LocalDate` 相当の値をRoomに保存できる
- [x] `logDateZoneId: String` をRoomに保存できる
- [x] `dayBoundaryMinutes: Int` をRoomに保存できる
- [x] 主要Entityに `ownerId: String` が保存されている
- [x] 主要Entityに `deletedAtEpochMillis: Long?` が保存されている
- [x] MVPでは `ownerId: String = "local"` を使う方針が明確になっている
- [x] `MessageEntity` 単体で `logDate: String`、`logDateZoneId: String`、`dayBoundaryMinutes: Int` を持っている
- [x] `role: MessageRole`、`syncStatus: SyncStatus`、`summaryType: SummaryType` などの共有ドメイン値を保存形式へ変換できる
- [x] DailyThreadに紐づくMessageを取得できる
- [x] `logDate: String` の範囲でMessageを取得できる
- [x] Messageに紐づくTagを取得できる
- [x] Summaryに紐づくSummaryMetricを取得できる
- [x] in-memory RoomのUnit Testが成功する
- [x] このイシューではRepository、UI、Backend連携が実装されていない

## 確認方法

AndroidのUnit Testで確認する。

- in-memory Room Databaseを作成できる
- DailyThreadをinsertして取得できる
- Messageをinsertして `dailyThreadId: String` と `logDate: LocalDate` 相当の値で取得できる
- Messageを `logDate: String` の範囲で取得できる
- TagとMessageTagをinsertして、Messageに紐づくTagを取得できる
- SummaryとSummaryMetricをinsertして、Summaryに紐づくSummaryMetricを取得できる
- 共有ドメイン値がRoom保存文字列と相互変換できる
- ForeignKey制約に反するデータを保存できない

## 影響範囲

- UI: なし
- Android: Room Entity、DAO、Database、TypeConverter、Unit Test
- Backend: なし
- DB: AndroidローカルDBスキーマ
- AI: 将来のタグ・サマリー保存先に影響
- Docs: 必要に応じて `docs/architecture.md`、`docs/testing.md`

## 未決事項

なし

## 確認状況

- in-memory RoomのUnit Testは追加済み
- Codex環境で `NikkiDatabaseTest` の実行に成功済み
- 実行時は、Norton Web/Mail ShieldのTLS検査証明書を含む一時truststoreを `android/.gradle/codex-cacerts` に作成し、`JAVA_TOOL_OPTIONS` で指定した
- Kotlin daemonがサンドボックス外の一時領域にアクセスして失敗したため、`-Dkotlin.compiler.execution.strategy=in-process` を指定して実行した
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest --tests app.lifelog.nikki.data.local.NikkiDatabaseTest`

## 確定事項

### 配置方針

- Entityは `app.lifelog.nikki.data.local.entity` に置く
- DAOは `app.lifelog.nikki.data.local.dao` に置く
- Databaseは `app.lifelog.nikki.data.local` に置く
- TypeConverterは `app.lifelog.nikki.data.local.converter` に置く
- EntityをDomain Modelとして使い回さない

### Room Database

- Database名: `nikki.db`
- Database class名: `NikkiDatabase`
- MVP初期version: `1`
- `exportSchema` は `true` とし、Room schema jsonを `android/app/schemas` に出力する

### 保存形式

- `id: String` はUUID文字列として保存する
- `ownerId: String` はデータ所有者IDとして保存する
- MVPでは `ownerId: String = "local"` を使う
- `createdAt: Instant` は `createdAtEpochMillis: Long` として保存する
- `updatedAt: Instant` は `updatedAtEpochMillis: Long` として保存する
- `occurredAt: Instant?` は `occurredAtEpochMillis: Long?` として保存する
- 論理削除は `deletedAtEpochMillis: Long?` として保存する
- `logDate: LocalDate` はISO-8601日付文字列 `YYYY-MM-DD` として保存する
- `logDateZoneId: String` はIANA timezone IDとして保存する
- `dayBoundaryMinutes: Int` は0時からの分数として保存する
- 共有ドメイン値はAPI契約と同じ文字列で保存する

### DailyThreadEntity

日付ごとのチャット履歴のまとまり。

主要フィールド:

- `id: String`
- `ownerId: String`
- `logDate: String`
- `logDateZoneId: String`
- `dayBoundaryMinutes: Int`
- `createdAtEpochMillis: Long`
- `updatedAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`
- `syncStatus: String`

制約:

- `ownerId`、`logDate`、`logDateZoneId`、`dayBoundaryMinutes` の組み合わせを一意にする
- `ownerId` と `logDate` にIndexを設定する

### MessageEntity

チャット画面に表示される1つの発言。

主要フィールド:

- `id: String`
- `ownerId: String`
- `dailyThreadId: String`
- `logDate: String`
- `logDateZoneId: String`
- `dayBoundaryMinutes: Int`
- `role: String`
- `text: String`
- `replyRequested: Boolean`
- `source: String`
- `occurredAtEpochMillis: Long?`
- `createdAtEpochMillis: Long`
- `updatedAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`
- `syncStatus: String`

制約:

- `dailyThreadId` は `DailyThreadEntity.id` を参照する
- `dailyThreadId` と `createdAtEpochMillis` にIndexを設定する
- `ownerId`、`logDate`、`createdAtEpochMillis` にIndexを設定する
- `role` は `user`、`assistant`、`system` のいずれかを保存する

### TagEntity

Messageや期間サマリーに付与される分類ラベル。

主要フィールド:

- `id: String`
- `ownerId: String`
- `name: String`
- `createdAtEpochMillis: Long`
- `updatedAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`
- `syncStatus: String`

制約:

- `ownerId` と `name` の組み合わせを一意にする

### MessageTagEntity

MessageとTagの中間テーブル。

主要フィールド:

- `messageId: String`
- `tagId: String`
- `createdAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`

制約:

- `messageId` と `tagId` の組み合わせを主キーにする
- `messageId` は `MessageEntity.id` を参照する
- `tagId` は `TagEntity.id` を参照する

### SummaryEntity

一定期間のログをAIがまとめたもの。

主要フィールド:

- `id: String`
- `ownerId: String`
- `summaryType: String`
- `periodStartLogDate: String`
- `periodEndLogDate: String`
- `body: String`
- `aiComment: String?`
- `promptProfileId: String`
- `generatedAtEpochMillis: Long`
- `createdAtEpochMillis: Long`
- `updatedAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`
- `syncStatus: String`

制約:

- `ownerId`、`summaryType`、`periodStartLogDate`、`periodEndLogDate` にIndexを設定する
- `summaryType` は `daily`、`weekly`、`monthly` のいずれかを保存する

### SummaryMetricEntity

Summaryに紐づく集計値。

主要フィールド:

- `id: String`
- `ownerId: String`
- `summaryId: String`
- `metricType: String`
- `label: String`
- `value: Double`
- `createdAtEpochMillis: Long`
- `deletedAtEpochMillis: Long?`

制約:

- `summaryId` は `SummaryEntity.id` を参照する
- `ownerId`、`summaryId`、`metricType` にIndexを設定する
- `metricType` は `tag_count`、`person_count`、`emotion_count`、`episode_score` のいずれかを保存する
