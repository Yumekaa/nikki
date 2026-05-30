# 006 Message Repositoryを作成する

## 目的

Roomに保存されたDailyThreadとMessageを、Domain層から扱いやすい形で保存・取得できるRepositoryを作成する。

このイシューでは、Room DAOを直接UIやUseCaseから触らないための境界を作る。チャット画面からの入力保存やAI応答取得は対象外とする。

## 背景

005でRoomスキーマを作成した後、アプリ内の処理がRoom EntityやDAOへ直接依存すると、UI・Domain・Dataの責務が混ざりやすい。

Repositoryは、Domain ModelとRoom Entityの変換、DailyThreadの作成・取得、Messageの保存・取得、`logDate: LocalDate` 範囲検索を担当する。

004で実装する `logDate: LocalDate` 計算と、005で定義する `ownerId: String = "local"`、`deletedAtEpochMillis: Long?`、`syncStatus: SyncStatus` の保存方針を前提にする。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/issues/004-implement-log-date-calculation.md`
- `docs/issues/005-create-room-schema.md`
- `docs/domain.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/code-guidelines.md`

## 対象範囲

- Message保存・取得用のRepository interfaceを作成する
- Roomを使うRepository実装を作成する
- Message用Domain Modelを作成する
- DailyThread用Domain Modelを作成する
- Domain ModelとRoom Entityのmapperを作成する
- `logDate: LocalDate` のDailyThreadを取得または作成できるようにする
- MessageをRoomへ保存できるようにする
- `dailyThreadId: String` でMessage一覧を取得できるようにする
- `logDate: LocalDate` でMessage一覧を取得できるようにする
- `logDate: LocalDate` の範囲でMessage一覧を取得できるようにする
- 画面表示用のMessage一覧取得は `Flow<List<Message>>` で監視できるようにする
- 論理削除済みMessageを通常取得から除外する
- RepositoryのUnit Testを追加する

## 対象外

- UI実装
- ViewModel実装
- チャット入力欄からの保存処理
- AI応答API呼び出し
- AI応答Messageの自動生成
- タグ生成
- サマリー生成
- Backend連携
- DynamoDB同期
- 物理削除の実装
- リモートGit操作・履歴改変

## 実装タスク

- [x] `MessageRepository` interfaceを作成する
- [x] `RoomMessageRepository` を作成する
- [x] `Message` Domain Modelを作成する
- [x] `DailyThread` Domain Modelを作成する
- [x] `MessageEntity` と `Message` のmapperを作成する
- [x] `DailyThreadEntity` と `DailyThread` のmapperを作成する
- [x] `logDate: LocalDate` のDailyThreadを取得または作成する処理を実装する
- [x] Message保存処理を実装する
- [x] `dailyThreadId: String` によるMessage取得処理を実装する
- [x] `logDate: LocalDate` によるMessage取得処理を実装する
- [x] `logDate: LocalDate` 範囲によるMessage取得処理を実装する
- [x] 画面表示用のMessage一覧取得は `Flow<List<Message>>` で実装する
- [x] 保存・作成・範囲取得などの単発処理は `suspend` 関数で実装する
- [x] `deletedAtEpochMillis: Long?` が入っているMessageを通常取得から除外する
- [x] `ownerId: String = "local"` をMVP既定値として扱う
- [x] RepositoryのUnit Testを追加する

## 受け入れ条件

- [x] Domain層またはData境界に `MessageRepository` interfaceが定義されている
- [x] Data層にRoom実装の `RoomMessageRepository` が定義されている
- [x] UIやPresentationがRoom DAOを直接呼ばなくてもMessageを保存・取得できる
- [x] `Message` Domain ModelがRoom Entityに依存していない
- [x] `DailyThread` Domain ModelがRoom Entityに依存していない
- [x] `createdAt: Instant`、`logDate: LocalDate`、`logDateZoneId: String`、`dayBoundaryMinutes: Int` をDomain Modelとして扱える
- [x] Room保存時に `createdAt: Instant` が `createdAtEpochMillis: Long` へ変換される
- [x] Room保存時に `logDate: LocalDate` がISO-8601日付文字列へ変換される
- [x] `role: MessageRole`、`source: Source`、`syncStatus: SyncStatus` が保存文字列と相互変換される
- [x] `logDate: LocalDate` のDailyThreadが存在しない場合は作成される
- [x] `logDate: LocalDate` のDailyThreadが存在する場合は再利用される
- [x] Messageを保存できる
- [x] `dailyThreadId: String` でMessageを作成日時順に取得できる
- [x] `logDate: LocalDate` でMessageを作成日時順に取得できる
- [x] `dailyThreadId: String` のMessage一覧を `Flow<List<Message>>` として監視できる
- [x] `logDate: LocalDate` のMessage一覧を `Flow<List<Message>>` として監視できる
- [x] `logDate: LocalDate` の範囲でMessageを作成日時順に取得できる
- [x] 論理削除済みMessageが通常取得に含まれない
- [x] RepositoryのUnit Testが成功する
- [x] このイシューではUI、AI応答API、Backend連携が実装されていない

## 確認方法

AndroidのUnit Testで確認する。

- in-memory Room Databaseを使って `RoomMessageRepository` をテストできる
- DailyThreadがない状態でMessageを保存するとDailyThreadも作成される
- 同じ `logDate: LocalDate`、`logDateZoneId: String`、`dayBoundaryMinutes: Int`、`ownerId: String` のMessage保存時にDailyThreadが再利用される
- Message保存後、`dailyThreadId: String` で取得できる
- Message保存後、`logDate: LocalDate` で取得できる
- Message保存後、`Flow<List<Message>>` の購読結果が更新される
- 複数日のMessageを保存後、`logDate: LocalDate` 範囲で取得できる
- `deletedAtEpochMillis: Long?` が入ったMessageは通常取得に含まれない
- Domain ModelとRoom Entityの変換で値が欠落しない

## 影響範囲

- UI: なし
- Android: Domain Model、Repository interface、Room Repository実装、mapper、Unit Test
- Backend: なし
- DB: Room DAO利用、既存Roomスキーマの利用
- AI: 将来のAI応答保存処理の入口に影響
- Docs: 必要に応じて `docs/architecture.md`、`docs/testing.md`

## 未決事項

なし

## 確認状況

- `RoomMessageRepositoryTest` を追加済み
- Codex環境で `RoomMessageRepositoryTest` の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest --tests app.lifelog.nikki.data.repository.RoomMessageRepositoryTest`

## 確定事項

### 配置方針

- Repository interfaceは `app.lifelog.nikki.domain.repository` に置く
- Domain Modelは `app.lifelog.nikki.domain.model` に置く
- Room Repository実装は `app.lifelog.nikki.data.repository` に置く
- mapperは `app.lifelog.nikki.data.mapper` に置く
- Room DAOをUI層やPresentation層から直接呼ばない

### MessageRepository

想定する主な操作:

- `saveMessage(message: Message): Message`
- `getOrCreateDailyThread(logDate: LocalDate, logDateZoneId: String, dayBoundaryMinutes: Int, ownerId: String): DailyThread`
- `observeMessagesByDailyThreadId(dailyThreadId: String): Flow<List<Message>>`
- `observeMessagesByLogDate(logDate: LocalDate): Flow<List<Message>>`
- `getMessagesByLogDateRange(start: LocalDate, endInclusive: LocalDate): List<Message>`

保存・作成などの単発処理は `suspend` 関数で実装する。画面表示に使うMessage一覧取得は `Flow<List<Message>>` を返す。サマリー生成など単発処理で使う範囲取得は `suspend` 関数で実装する。

### 既定値

- `ownerId: String = "local"`
- `logDateZoneId: String = "Asia/Tokyo"`
- `dayBoundaryMinutes: Int = 240`
- 新規保存時の `syncStatus: SyncStatus = local_only`
- 新規保存時の `deletedAt: Instant? = null`

### 保存方針

- RepositoryはDomain Modelを受け取り、Room Entityへ変換して保存する
- RepositoryはRoom Entityを取得し、Domain Modelへ変換して返す
- `MessageEntity` をDomain Modelとして使い回さない
- `DailyThreadEntity` をDomain Modelとして使い回さない
- 物理削除ではなく論理削除を前提にする
- 通常の取得処理では `deletedAtEpochMillis: Long?` がnullのデータだけを返す
