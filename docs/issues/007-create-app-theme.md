# 007 アプリテーマを整える

## 目的

Material Designベースで、人生ログアプリとして使いやすい色、余白、タイポグラフィの土台を整える。

## 背景

初期Androidプロジェクトのテーマはテンプレート由来の紫系パレットのままである。今後のチャット画面、履歴画面、サマリー画面を作る前に、日常的に開きやすく、読み返しやすい落ち着いたテーマへ置き換える。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`

## 対象範囲

- Compose Material3のLight/Dark ColorSchemeを定義する
- アプリ固有の色名を定義する
- Dynamic Colorの既定値を決める
- 基本Typographyを定義する
- テーマ関数を既存Compose構成で使える状態にする

## 対象外

- 画面UI実装
- ナビゲーション実装
- チャット画面実装
- アイコンや画像アセット作成
- リモートGit操作・履歴改変

## 実装タスク

- [x] テンプレート由来の紫系色名を置き換える
- [x] Light ColorSchemeを定義する
- [x] Dark ColorSchemeを定義する
- [x] Dynamic Colorの既定値を決める
- [x] TypographyをUIガイドラインに合わせて整える
- [x] `LifeLogAppTheme` が新テーマを適用する
- [x] 必要な確認を実行する

## 受け入れ条件

- [x] アプリテーマがテンプレート由来の紫系パレットに依存していない
- [x] Light/Dark ColorSchemeが定義されている
- [x] 背景、surface、primary、secondary、errorなど主要色が指定されている
- [x] Dynamic Colorはアプリ固有テーマを優先する既定値になっている
- [x] Typographyが本文、タイトル、ラベルで使える状態になっている
- [x] `LifeLogAppTheme` を通してMaterialThemeへ反映されている
- [x] このイシューでは画面UI、ナビゲーション、Repositoryが実装されていない

## 確認方法

- Android Unit Testまたはビルド相当のGradleタスクが成功すること
- テーマ関連ファイルにテンプレート由来の `Purple` / `Pink` 色名が残っていないこと

## 影響範囲

- UI: Compose Material3テーマ
- Android: `ui.theme`
- Backend: なし
- DB: なし
- AI: なし
- Docs: `docs/issues/README.md`

## 未決事項

なし

## 確認状況

- テーマ関連ファイルにテンプレート由来の `Purple` / `Pink` 色名が残っていないことを確認済み
- Codex環境で `:app:testDebugUnitTest` の成功を確認済み
- 実行コマンド: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
