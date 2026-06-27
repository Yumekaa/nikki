# 049 Android UI構造を監査してリファクタ計画を確定する

## 目的

RPG UI刷新に入る前にAndroid UI周辺の構造を監査し、振る舞いを変えずに整理すべき責務、共通化すべきUI部品、分割すべき巨大ファイルを特定する。

監査結果をもとに、UI刷新と構造変更を混在させず、安全に実装できるリファクタイシューを確定する。

## 背景

現行アプリは主要機能が動作する状態まで成長した一方、`MainActivity`と各画面Composableが大きくなり、依存生成、ナビゲーション、一覧、詳細、ダイアログ、状態表示など複数の責務を持っている。

全面的なUI刷新では共通部品と画面構造を大きく変更する。現在の責務分割を確認せずに見た目の変更とリファクタを同時に行うと、不具合が発生した際に原因を切り分けにくい。

そこで、まずコードを変更しない監査を行う。その後、必要な範囲だけを「振る舞い不変のリファクタ」として独立させる。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/ui-guidelines.md`
- `docs/testing.md`
- `docs/issues/048-define-rpg-ui-redesign.md`

## 対象範囲

- Android UI周辺の責務と依存関係を調査する
  - `MainActivity`
  - `ui/theme`
  - `ui/component`
  - `ui/screen`
  - `presentation`のUiStateとViewModel
- 次の観点で改善候補を整理する
  - Activityに集中している依存生成と画面組み立て
  - ナビゲーションの責務
  - Stateful/Stateless Composableの境界
  - 一覧・詳細・ダイアログ・メニューの分割
  - 複数画面で重複する状態表示とUI表現
  - 保存用モデル、ドメインモデル、表示用モデルの境界
  - PreviewとUIテストを追加しやすい構造
- 改善候補を以下へ分類する
  - UI刷新前に必要
  - UI刷新と同時でよい
  - 今回は触らない
- 振る舞い不変のリファクタに必要なテストと確認手順を整理する
- 監査結果から、後続のリファクタイシューを実装可能な粒度で作成する

## 対象外

- コードの変更
- UIデザインの実装
- 既存画面の文言・挙動変更
- Backend、API、Room、AI処理のリファクタ
- 動作しているUseCaseやRepositoryの全面的な再設計
- 新しいDIフレームワークやナビゲーションライブラリの導入決定
- デプロイ

## 実装タスク

- [x] Android UI関連ファイルの責務と依存関係を一覧化する
- [x] `MainActivity`が担っている責務を分類する
- [x] 各ScreenのStateful/Stateless境界とファイル構成を確認する
- [x] 一覧、詳細、ダイアログ、メニュー、状態表示の分割候補を整理する
- [x] 共通化候補と、画面固有のまま残すべき要素を分ける
- [x] UiState、ViewModel、Composable間の責務漏れを確認する
- [x] 現行テストで保護されている挙動と不足している確認を整理する
- [x] 改善候補を「刷新前」「刷新と同時」「対象外」に分類する
- [x] 監査結果を`docs/worklog/2026-06-27-android-ui-structure-audit.md`へ記録する
- [x] 振る舞い不変のリファクタイシューを作成する

## 受け入れ条件

- [x] UI周辺の主要ファイルについて、現在の責務と問題点が説明できる
- [x] UI刷新前に必要なリファクタと、刷新と同時に行う整理が区別されている
- [x] 共通化する部品と、画面固有のまま残す部品が区別されている
- [x] Backend、DB、AI処理など今回触らない範囲が明確になっている
- [x] 振る舞い不変を確認するテスト・手動確認項目が定義されている
- [x] 後続のリファクタイシューが単独実行可能な粒度になっている
- [x] ユーザが監査結果とリファクタ範囲を確認・承認している

## 確認方法

1. `MainActivity`、各Screen、ViewModel、UiState、UI component、themeの参照関係を確認する
2. 現在の主要導線と状態を一覧化し、リファクタ時に守る振る舞いを確認する
3. 改善候補ごとに、必要性、変更範囲、リスク、実施タイミングが記録されていることを確認する
4. 後続イシューだけを読んで、実装範囲と完了条件が判断できることを確認する
5. ユーザが監査結果と後続イシューを確認・承認する

## 影響範囲

- UI: Android UI全体を調査するが変更しない
- Android: `MainActivity`、theme、component、screen、presentationを調査する
- Backend: 対象外
- DB: 対象外
- AI: 対象外
- Docs: 監査結果、`docs/architecture.md`、`docs/code-guidelines.md`、後続イシュー

## 未決事項

- App ContainerをActivity所有にするかApplication所有にするかは`050`で確定する
- Navigation Composeは導入せず、現行構成を明示的なApp Stateへ整理する
- ScreenはRoute、Stateless Screen、一覧・詳細など変更理由の異なる単位へ分ける
- UIテスト基盤は`053`、スクリーンショットテストはRPGデザインシステム実装時に再検討する
- リファクタは`050`から`053`へ分ける
