# 034 AIサマリー用DBを拡張する

## 目的

AIサマリーを、単なる本文とAIコメントだけでなく、日次・週次・月次ごとのセクション、ハイライト、集計として保存できるようにする。

## 背景

サマリーは、ログを事務的に列挙するものではなく、後から見返して面白い「生活の編集版」として扱う。現在のSummaryは `body` と `aiComment` を保存できるが、感情推定、トピック、行動ログ、名言・迷言、AIが見つけたパターンなどを構造化して扱うには不足している。

将来UIをよりかわいく、読み返したくなる形にするためにも、AIサマリーの構造をDBに保存できるようにする。

## 関連ドキュメント

- `docs/domain.md`
- `docs/api-contract.md`
- `docs/ui-guidelines.md`
- `docs/testing.md`
- `docs/spec/life_log_app_spec.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/spec/summary_generation_format.md`

## 対象範囲

- Summaryに紐づくセクション保存形式を設計する
- 読んで面白い切り抜きは `summary_sections` に統合して保存する
- 既存 `summary_metrics` の役割を整理する
- Room Entity / DAO / Repository / Mapperを追加・更新する
- Room migrationを追加する
- サマリー詳細UIで構造化セクションを表示できる最低限の表示モデルを追加する
- Android compile / unit testで確認する
- 関連ドキュメントを更新する

## 対象外

- Backend `POST /ai/summaries` の実装
- AIサマリー生成プロンプトの実装
- デザインを完成形までかわいくすること
- 名言・迷言から元Messageへ遷移するUI
- デプロイ実行

## 実装タスク

- [x] `summary_sections` のEntity/Domain Modelを設計する
- [x] 読んで面白い切り抜きは `summary_sections` に統合すると決める
- [x] `summary_metrics` とsectionsの使い分けを決める
- [x] Room DAOを追加する
- [x] RepositoryとMapperを追加する
- [x] サマリー詳細UIの表示モデルを更新する
- [x] Room migrationを追加する
- [x] Android compile / unit testで確認する
- [x] 関連ドキュメントを更新する

## 受け入れ条件

- [x] 日次サマリーの感情推定、トピック、印象的な発言、行動ログ、小さな変化を保存できる
- [x] 週次サマリーのテーマ、感情推移、出来事、よく出た単語、パターンを保存できる
- [x] 月次サマリーのテーマ、主人公イベント、成長ログ、名言・迷言、先月からの変化を保存できる
- [x] 既存Summaryデータが壊れない
- [x] サマリー詳細画面で保存済みセクションを確認できる
- [x] Android unit testが成功する
- [ ] ユーザが実機またはプレビューで表示を確認し、承認する

## 確認方法

1. Android unit testを実行する
2. サンプルSummaryにセクションを保存し、詳細画面で確認する
3. 既存Summaryの詳細表示が壊れていないことを確認する
4. ユーザが表示を確認し、承認する

## 影響範囲

- UI: サマリー詳細
- Android: Room / Repository / Mapper / Summary Presentation
- Backend: なし
- DB: Room schema
- AI: 将来のAIサマリー保存形式
- Docs: Domain、API契約、UIガイド、技術設計、サマリー生成フォーマット

## 確定事項

- `summary_highlights` は分けず、読んで面白い切り抜きは `summary_sections` に統合する。
- MVP中でもRoom migrationを追加し、既存Summaryを壊さない方針にする。
