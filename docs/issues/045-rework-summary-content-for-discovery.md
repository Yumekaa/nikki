# 045 サマリー内容を発見・変化中心へ作り直す

## 目的

サマリーを「事務的な要約」から、「あとから読み返して発見がある編集版」へ作り直す。

要約本文を廃止し、各セクションを最大3件に厳選したうえで、「発見・変化・パターン」を主役にする。「今週はやたらReactの話をしていた」「『辞めたい』が今月3回目」のような、自分でも気づいていなかった気づきを返す状態にする。

## 背景

実機のサマリー詳細では「本文」セクションが単なる要約になっており、価値がないとユーザーが感じている。また「今日のトピック」「今日の行動ログ」が網羅的すぎて、読み返す面白さがない。

現状の構造と問題点。

- `body`（本文）は `openai-summary-provider.ts` で必須フィールド（`readRequiredString`）。ただし `docs/spec/summary_generation_format.md` にはセクション定義すらなく、実質「事務的要約」になっている。
- 日次の `daily_topics` は主要トピック3〜5件、`action_log` は最大5件で、網羅的になりやすい。
- 週次・月次も同様に網羅寄りのセクションが多い。
- 週次の「よく出た単語」(`frequent_words`) は本文中の生の頻出語で、`043` でタグをトピック分類へ作り直したことにより、タグ出現回数の集計と役割が重複する。

ユーザーが本当に求めているのは、`.local-only/omosiroku-nai/issue.txt` で言語化されたとおり「要約」ではなく「発見・パターン・変化・意外な事実」である。設計方針はユーザーと合意済み。

- 「本文」(body) を廃止し、セクションとAIコメント中心にする
- どのセクションも最大3件に統一して厳選し、網羅感をなくす
- 「発見・変化・パターン」系のセクションを主役に格上げ・追加する
- トピックやテーマの出現回数ランキング（数値集計）はセクションで列挙せず、タグ出現回数の集計（`tag_count` metric）に寄せる。確定集計の実装は `047` で行う
- 「よく出た単語」セクションは廃止する（タグ集計と重複するため）

なお、`issue.txt` にある「人生の伏線回収アプリ」「発見の長期蓄積・再発見」のような大型構想は、本イシューの対象外とし、将来の大型イシューで扱う。本イシューは現行サマリー構成をベースにした内容改善に絞る。

## 確定後のセクション構成

すべてのセクションは最大3件。「発見・変化・パターン」系を主役の位置に置く。

### 日次サマリー（週次・月次の材料となる軽い切り取り）

- 今日のトピック: 最大2件（厳選した名詞のみ。出現回数ランキングは出さない）
- 今日の印象的な発言: 1件（原文改変禁止）
- 今日の発見・変化: 1件（旧「AIが見つけた小さな変化」を主役へ格上げ）
- 今日の感情推定: 最大2件
- 廃止: 今日の行動ログ

### 週次サマリー（読む主役）

- 今週のテーマ: 最大3件（テーマ名＋短い解釈。出現回数ランキングは `tag_count` metric が担う）
- AIが見つけたパターン: 最大2件（主役）
- 今週の意外な発見: 最大2件（新設。発見主役）
- 今週の出来事: 最大2件
- 感情の流れ: 山と谷の要点のみ（曜日ごとの網羅をやめる）
- 廃止: よく出た単語（タグ集計と重複）

### 月次サマリー（章として読む）

- 今月のテーマ: 1件
- 先月からの変化: 最大3件（感情・トピック・行動、主役）
- AIが見つけたパターン: 最大2件（新設。発見主役）
- 今月の主人公イベント: 最大3件
- 今月の名言・迷言: 最大2件
- 廃止: 成長ログ（主人公イベントへ統合）

## 関連ドキュメント

- `docs/spec/summary_generation_format.md`
- `docs/domain.md`
- `docs/api-contract.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/testing.md`
- `docs/issues/034-extend-summary-db-for-ai-sections.md`
- `docs/issues/035-implement-ai-summary-generation-api.md`
- `docs/issues/036-connect-android-summary-generation-to-ai.md`
- `docs/issues/043-rework-tag-generation-for-aggregation.md`
- `docs/issues/046-markdown-rendering-for-summary-and-chat.md`
- `docs/issues/047-aggregate-tag-counts-for-summary-metrics.md`

## 対象範囲

### Backend

- `backend/src/providers/openai-summary-provider.ts` から `body` を廃止する
  - プロンプトの出力形式から `body` を外す
  - 正規化処理（`normalizeGeneratedSummary` の `readRequiredString(summary.body)`）から `body` を撤去する
- サマリー生成プロンプトを、上記「確定後のセクション構成」に合わせて書き換える
  - 各セクションを最大3件に厳選する
  - 「発見・変化・パターン」系セクションを主役にする
  - 日次の行動ログ、週次のよく出た単語、月次の成長ログを廃止・統合する
  - トピック・テーマのセクションでは出現回数ランキングを列挙しない（数値は `tag_count` metric へ寄せる）
  - 推定や傾向は断定しすぎない、医療・診断的な言い方はしない、という既存の安全方針は維持する
- `backend/src/dto/summaries.ts` から `body` を撤去する
- Backend unit test（サマリープロバイダ・ハンドラ）を新構成に合わせて更新する

### Android

- `body` の保存・表示を撤去する
  - DTO、`SummaryEntity`、Mapper、`SummaryListItemUi`（`body` / `bodyPreview`）、`SummaryListScreen` の「本文」表示を撤去する
  - 一覧 `SummaryRow` のプレビューを、`bodyPreview` から AIコメント冒頭へ差し替える
- Room schema 変更では `summaries.body` を撤去するための `MIGRATION_2_3` を追加する
  - 日記本文・タグ・タグ紐づけは保持する
  - 既存サマリーは `body` 以外のメタ情報、AIコメント、メトリクス、セクションを保持する
  - 全DBを破棄する `fallbackToDestructiveMigration` は使わない
- Android unit test を更新する

### Docs

- `docs/spec/summary_generation_format.md` を「確定後のセクション構成」に合わせて全面更新する
- `docs/domain.md` の Summary 定義から「本文」を外し、発見・変化・パターン中心の説明へ更新する
- `docs/api-contract.md` の `/ai/summaries` レスポンスから `body` を撤去し、新セクション方針を反映する
- 必要に応じて `docs/spec/life_log_app_technical_design.md` を更新する

## 対象外

- Markdown対応（AI出力・UI表示）→ `046` で対応する
- タグ出現回数の確定集計（`tag_count` metric の集計ロジック）→ `047` で対応する
- `issue.txt` の「伏線回収」「発見の長期蓄積・再発見」の大型構想
- サマリー生成の対象期間・生成トリガー・生成導線の変更
- `tag_count` 以外の SummaryMetric（person_count / emotion_count / episode_score）の集計ロジック変更
- 追加の破壊的マイグレーション
- デプロイ実行

## 実装タスク

- [x] Backendプロンプトから `body` を外し、出力形式を更新する
- [x] Backend正規化から `body` 必須を撤去する
- [x] 日次・週次・月次のセクションを「確定後のセクション構成」へ書き換える（各最大3件、発見主役、廃止・統合を反映）
- [x] トピック・テーマセクションから出現回数ランキングの列挙を外す
- [x] `dto/summaries.ts` から `body` を撤去する
- [x] Backend unit test を更新する
- [x] Android の DTO / Entity / Mapper / UiState / UI から `body` を撤去する
- [x] 一覧プレビューを AIコメント冒頭へ差し替える
- [x] Room schema を更新し、2→3 migrationで既存の日記本文・タグを保持する
- [x] Android unit test を更新する
- [x] 関連 Docs を更新する
- [x] Prettier / ESLint を実行できる範囲で実行する

## 受け入れ条件

- [x] サマリー詳細に「本文」セクションが表示されない
- [x] 生成されるサマリーが、要約ではなくセクションとAIコメント中心になる
- [x] どのセクションも最大3件で、トピックや出来事が以前より少数・象徴的になる
- [x] 「発見・変化・パターン」系セクションがサマリーの主役として含まれる
- [x] 日次の行動ログ、週次のよく出た単語、月次の成長ログが生成されない
- [x] トピック・テーマセクションに出現回数ランキングが列挙されない
- [x] 一覧のプレビューがAIコメント冒頭で表示される
- [x] Backend unit test が成功する
- [x] Android unit test が成功する
- [ ] ユーザが実機で生成結果を確認し、承認する

## 確認方法

1. Backend unit test を実行する
2. Android unit test を実行する
3. 実機で日次・週次・月次サマリーを生成し、本文が消え、各セクションが厳選され、発見・変化・パターン中心になっていることを確認する
4. CloudWatch で AI生返答と正規化後サマリーを確認し、新構成に沿っているか確認する
5. ユーザが生成結果を確認・承認する

## 影響範囲

- UI: サマリー一覧・詳細（`SummaryListScreen`）
- Android: Summary の DTO / Entity / Mapper / UiState / UI、Room schema
- Backend: Summary provider（プロンプト・正規化）、Summary DTO、ハンドラ
- DB: Summary 関連テーブル（`summaries.body` 撤去。日記本文・タグは保持）
- AI: サマリー生成プロンプト
- Docs: サマリー生成フォーマット仕様、Domain、API契約、必要に応じて技術設計

## 未決事項

- なし（確定済み）

確定事項として明記する。

- 「今週の意外な発見」「AIが見つけたパターン」は独立セクションとして新設する（「確定後のセクション構成」のとおり）
- 感情推定は本イシューではセクションとして残す（将来 `emotion_count` metric へ寄せる検討は別イシュー）
