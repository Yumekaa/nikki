# 001 Androidプロジェクトを作成する

## 目的

人生ログアプリ（仮）のAndroidアプリ開発を開始できるように、Kotlin / Jetpack ComposeベースのAndroidプロジェクトを作成する。

このイシューでは、アプリの機能実装には入らず、以降のRoom保存・チャット画面・履歴画面などを実装できる最小限の土台を整える。

## 背景

MVPではAndroidアプリを中心に開発する。

初期実装では、ユーザ発言やAI応答などのデータをAndroid端末内のRoomに保存する。ただし、このイシューではRoomのEntityやDAOは作成せず、Androidプロジェクトの作成と基本構成の準備までを対象とする。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/testing.md`

## 対象範囲

- Androidプロジェクトを作成する
- Androidプロジェクトは `android/` 配下に置く
- アプリ表示名は `Nikki` とする
- Androidアプリの `applicationId` は `app.lifelog.nikki` とする
- Kotlinを使用する
- Jetpack Composeを使用する
- Material Designベースのテーマを使用できる状態にする
- アプリをビルドできる状態にする
- 初期画面として、空のプレースホルダー画面を表示できる状態にする
- 以降のイシューで機能追加しやすいディレクトリ構成を用意する
- Androidの基本的なテスト実行環境を用意する

## 対象外

- Roomの導入
- DailyThread / MessageなどのEntity作成
- チャットUIの実装
- 返信不要トグルの実装
- 日付別履歴画面の実装
- Backend連携
- AI応答生成
- タグ生成
- サマリー生成
- リモートGit操作・履歴改変

## 実装タスク

- [x] Androidプロジェクトを作成する
- [x] Androidプロジェクトを `android/` 配下に配置する
- [x] アプリ表示名を `Nikki` にする
- [x] `applicationId` を `app.lifelog.nikki` にする
- [x] Kotlin / Jetpack Composeを有効にする
- [x] Material Designベースの依存関係を追加する
- [x] アプリのエントリーポイントを作成する
- [x] 初期画面としてプレースホルダー画面を作成する
- [x] 最低限のテーマファイルを作成する
- [x] 今後の実装に向けたパッケージ/ディレクトリ構成を作成する
- [x] Androidのユニットテストを実行できる状態にする
- [x] プロジェクトに用意されている場合はフォーマット/チェックコマンドを確認する
- [x] 必要に応じて、実際のプロジェクト構成を `docs/architecture.md` に反映する

## 受け入れ条件

- [x] Androidプロジェクトが作成されている
- [x] Androidプロジェクトが `android/` 配下に配置されている
- [x] アプリ表示名が `Nikki` になっている
- [x] `applicationId` が `app.lifelog.nikki` になっている
- [x] Kotlinで実装できる状態になっている
- [x] Jetpack Composeで画面を作成できる状態になっている
- [x] アプリをビルドできる
- [x] アプリ起動時にプレースホルダー画面が表示される
- [x] UI、Presentation、Domain、Dataなどの責務を分けられるディレクトリ構成の入口がある
- [x] Androidのユニットテストを実行できる
- [x] このイシューではRoom、チャット機能、AI連携が実装されていない

## 確認方法

実装時に、実際のプロジェクト構成に合わせて以下を確認する。

- Androidプロジェクトを開ける
- Gradle syncが成功する
- Debugビルドが成功する
- アプリを起動するとプレースホルダー画面が表示される
- Androidのユニットテストが実行できる
- プロジェクトにフォーマットやLintコマンドがある場合、それらが実行できる

## 影響範囲

- UI: 初期プレースホルダー画面のみ
- Android: プロジェクト土台、Gradle設定、Compose設定
- Backend: なし
- DB: なし
- AI: なし
- Docs: 実際のディレクトリ構成が決まった場合、`docs/architecture.md` の更新が必要

## 確定事項

- プロジェクト名: `LifeLogApp`
- Androidプロジェクト配置: `android/`
- アプリ表示名: `Nikki`
- applicationId: `app.lifelog.nikki`
- min SDK: `24`
- target SDK: `36`
- 初期画面の表示文言: `Nikki` / `Ready to start today's life log.`
- HTTPクライアント: Retrofit
- DIライブラリ: 初期は導入しない。手動DIで始める
