# 004 logDate計算を実装する

## 目的

日本時間の朝4時区切りで、Messageがどの日の日記に属するかを計算できるようにする。

このイシューでは、`createdAt: Instant` から `logDate: LocalDate` を求めるAndroid側のドメインロジックを実装する。Room保存や画面表示は対象外とする。

## 背景

このアプリでは、カレンダー上の日付そのものではなく、朝4時を日付の切り替え時刻として扱う。

例:

- `2026-04-27 03:59 Asia/Tokyo` は `2026-04-26` の日記
- `2026-04-27 04:00 Asia/Tokyo` は `2026-04-27` の日記

`createdAt: Instant` は世界共通の作成時刻を表す。`logDate: LocalDate` はアプリ上の日記日付であり、`logDateZoneId: String` と `dayBoundaryMinutes: Int` に依存して決まる。

MVPでは日本のみを対象とし、以下の固定値を使う。

- `logDateZoneId: String = "Asia/Tokyo"`
- `dayBoundaryMinutes: Int = 240`

将来、ユーザ設定でタイムゾーンや日付切り替え時刻を変更できるようにする場合も、計算関数の引数を差し替えられる形にしておく。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/domain.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/code-guidelines.md`

## 対象範囲

- Android側に `logDate: LocalDate` を計算するドメインロジックを実装する
- 入力値として `createdAt: Instant`、`zoneId: ZoneId`、`dayBoundaryMinutes: Int` を扱う
- MVP用の既定値として `Asia/Tokyo` と `240` 分を定義する
- 境界時刻ちょうどの扱いを実装する
- Unit Testで主要ケースを確認する
- 必要に応じて、日付計算方針を関連ドキュメントへ反映する

## 対象外

- Room Entity / DAOの作成
- Message保存処理
- DailyThread作成処理
- 日付別履歴画面
- サマリー生成
- Backend側の同等ロジック実装
- ユーザ設定画面
- 複数タイムゾーン対応UI
- リモートGit操作・履歴改変

## 実装タスク

- [x] Android Domain層に日付計算用の配置を作成する
- [x] `createdAt: Instant` から `logDate: LocalDate` を計算する関数を実装する
- [x] `zoneId: ZoneId` を引数として受け取れるようにする
- [x] `dayBoundaryMinutes: Int` を引数として受け取れるようにする
- [x] MVP既定値として `Asia/Tokyo` と `240` 分を定義する
- [x] `04:00:00.000` ちょうどを当日扱いにする
- [x] `04:00` より前を前日扱いにする
- [x] Unit Testを追加する
- [x] 関連ドキュメントの記述と実装を一致させる

## 受け入れ条件

- [x] `createdAt: Instant`、`zoneId: ZoneId`、`dayBoundaryMinutes: Int` から `logDate: LocalDate` を計算できる
- [x] `2026-04-26T18:59:00Z` を `Asia/Tokyo` / `240` 分で計算すると `2026-04-26` になる
- [x] `2026-04-26T19:00:00Z` を `Asia/Tokyo` / `240` 分で計算すると `2026-04-27` になる
- [x] `2026-04-27 03:59 Asia/Tokyo` 相当の時刻が前日扱いになる
- [x] `2026-04-27 04:00 Asia/Tokyo` 相当の時刻が当日扱いになる
- [x] 計算関数が端末の現在タイムゾーンに暗黙依存していない
- [x] MVP既定値として `logDateZoneId: String = "Asia/Tokyo"` が定義されている
- [x] MVP既定値として `dayBoundaryMinutes: Int = 240` が定義されている
- [x] Unit Testが成功する
- [x] このイシューではRoom保存、画面表示、Backend連携が実装されていない

## 確認方法

AndroidのUnit Testで確認する。

- `Asia/Tokyo` の朝4時前後で `logDate: LocalDate` が変わること
- `04:00` ちょうどが当日扱いになること
- `zoneId: ZoneId` と `dayBoundaryMinutes: Int` を変更した場合も関数の入力値に従って計算されること
- 端末の現在タイムゾーンを直接参照しないこと

## 影響範囲

- UI: なし
- Android: Domain層の日付計算ロジック、Unit Test
- Backend: なし
- DB: 将来のRoom Entityで保存する `logDate: LocalDate`、`logDateZoneId: String`、`dayBoundaryMinutes: Int` の方針に影響
- AI: サマリー生成対象期間の前提に影響
- Docs: `docs/domain.md`、`docs/spec/life_log_app_technical_design.md`、`docs/testing.md`

## 未決事項

なし

## 確認状況

- Unit Testは追加済み
- Codex環境で `:app:testDebugUnitTest` を実行し、`LogDateCalculatorTest` を含むAndroid Unit Test全体の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`

## 確定事項

- `createdAt: Instant` は世界共通の作成時刻として扱う
- `logDate: LocalDate` はアプリ上の日記日付として扱う
- `logDateZoneId: String` は `logDate: LocalDate` を計算したタイムゾーンIDとして扱う
- `dayBoundaryMinutes: Int` は日付切り替え時刻を0時からの分数で表す
- MVPでは `logDateZoneId: String = "Asia/Tokyo"` のみ対応する
- MVPでは `dayBoundaryMinutes: Int = 240` とする
- `04:00:00.000` ちょうどは当日扱いにする
- 保存済みの `logDate: LocalDate` は、後からユーザ設定が変わっても原則として再計算しない
