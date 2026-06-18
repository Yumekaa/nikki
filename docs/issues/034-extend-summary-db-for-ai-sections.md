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
- Summaryに紐づくハイライト保存形式を設計する
- 既存 `summary_metrics` の役割を整理する
- Room Entity / DAO / Repository / Mapperを追加・更新する
- Room migrationまたは開発中DBリセット方針を決める
- サマリー詳細UIで構造化セクションを表示できる最低限の表示モデルを追加する
- Android unit testを追加・更新する
- 関連ドキュメントを更新する

## 対象外

- Backend `POST /ai/summaries` の実装
- AIサマリー生成プロンプトの実装
- デザインを完成形までかわいくすること
- 名言・迷言から元Messageへ遷移するUI
- デプロイ実行

## 実装タスク

- [ ] `summary_sections` のEntity/Domain Modelを設計する
- [ ] 必要なら `summary_highlights` のEntity/Domain Modelを設計する
- [ ] `summary_metrics` とsections/highlightsの使い分けを決める
- [ ] Room DAOを追加する
- [ ] RepositoryとMapperを追加する
- [ ] サマリー詳細UIの表示モデルを更新する
- [ ] Room migrationまたは開発中DBリセット方針を決める
- [ ] Android unit testを追加・更新する
- [ ] 関連ドキュメントを更新する

## 受け入れ条件

- [ ] 日次サマリーの感情推定、トピック、印象的な発言、行動ログ、小さな変化を保存できる
- [ ] 週次サマリーのテーマ、感情推移、出来事、よく出た単語、パターンを保存できる
- [ ] 月次サマリーのテーマ、主人公イベント、成長ログ、名言・迷言、先月からの変化を保存できる
- [ ] 既存Summaryデータが壊れない
- [ ] サマリー詳細画面で保存済みセクションを確認できる
- [ ] Android unit testが成功する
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

## 未決事項

- `summary_sections` と `summary_highlights` を分けるか、sectionsに統合するか。
- MVP中のRoom migrationを実施するか、開発中DBリセットで進めるか。
