# 047 タグ出現回数を確定集計してサマリーの集計に出す

## 目的

週次・月次サマリーの「タグ集計」(`tag_count` metric) を、AI任せではなくRoomのタグデータから確定集計し、「その期間にどのトピックを何回話したか」のランキングとして表示できるようにする。

「今週はやたらReactの話をしていた」「今月は仕事の話が多かった」を、信頼できる数値で振り返れる状態にする。

## 背景

現状、サマリーの metrics は Backend が集計しておらず、AIが返した値をそのまま使っている。さらに日次・週次・月次のプロンプトに metrics の生成指示が一切ないため、実質的にタグ集計は機能しておらず、実機のサマリーでも「集計はまだありません」と空になっていた。

一方で、表示枠（「タグ」「人物」「感情」「印象的な出来事」）と `tag_count` という metricType は既に用意されている。

`043` でタグを「集計向けトピック分類」へ作り直し、`045` で「よく出た単語」セクションを廃止してトピックの数値集計をタグ集計へ寄せる方針を決めた。これにより、タグ出現回数が「何の話が多かったか」を表す正式な集計指標になる。そこで、タグ集計をAI任せにせず、Roomのタグ・メッセージタグ紐付けから確定集計する。

タグの紐付けデータ（`tags` / `message_tags`）はRoom内にあるため、集計はAndroid側のサマリー生成UseCaseで行うのが自然である。

## 関連ドキュメント

- `docs/domain.md`
- `docs/api-contract.md`
- `docs/spec/summary_generation_format.md`
- `docs/testing.md`
- `docs/issues/023-display-summary-metrics.md`
- `docs/issues/043-rework-tag-generation-for-aggregation.md`
- `docs/issues/045-rework-summary-content-for-discovery.md`

## 対象範囲

- 週次・月次サマリー生成時に、対象期間内の `message_tags` からタグごとの付与回数を集計し、`tag_count` の `SummaryMetric` として生成・保存する
  - 集計はAndroid側のサマリー生成UseCase（`GenerateWeeklySummaryUseCase` / `GenerateMonthlySummaryUseCase`）で行い、AIレスポンスの metrics に依存しない
  - 付与回数の多い順に並べ、`rank` を付ける
  - ランキング表示件数の上限を決める（例: 上位5件）
- サマリー詳細の「集計」枠（既存の `tag_count` 表示）にランキングが表示されることを確認する
- Android unit test を追加・更新する

## 対象外

- `tag_count` 以外の metric（`person_count` / `emotion_count` / `episode_score`）の集計
- タグ生成そのもの（`043`）
- 既存タグ供給範囲の変更（`044`）
- サマリーのセクション構成・本文廃止（`045`）
- Markdown対応（`046`）
- 日次サマリーでのタグ集計（必要性は未決事項で扱う）
- Backend側でのタグ集計実装
- デプロイ実行

## 実装タスク

- [ ] 対象期間内の `message_tags` からタグごとの付与回数を集計するクエリ・処理を追加する
- [ ] 集計結果を `tag_count` の `SummaryMetric` として生成・保存する
- [ ] 週次・月次の生成UseCaseに集計処理を組み込む
- [ ] ランキング表示件数の上限を実装する
- [ ] サマリー詳細の「集計」枠に表示されることを確認する
- [ ] Android unit test を追加・更新する
- [ ] 必要に応じて関連 Docs を更新する

## 受け入れ条件

- [ ] 週次・月次サマリーで、対象期間のタグ付与回数が `tag_count` として集計される
- [ ] 集計はAIレスポンスに依存せず、Roomのタグデータから計算される
- [ ] サマリー詳細の「集計」枠にタグ出現回数のランキングが表示される
- [ ] ランキングが付与回数の多い順に並ぶ
- [ ] Android unit test が成功する
- [ ] ユーザが実機で集計結果を確認し、承認する

## 確認方法

1. Android unit test を実行する
2. 複数日にタグが付いたデータで週次・月次サマリーを生成する
3. サマリー詳細の「集計」枠に、期間内のタグ出現回数ランキングが表示されることを確認する
4. 集計値が実際の付与回数と一致することを確認する
5. ユーザが結果を確認・承認する

## 影響範囲

- UI: サマリー詳細の「集計」枠（既存表示を利用）
- Android: 週次・月次サマリー生成UseCase、必要に応じて `TagDao` / `RoomTagRepository`、`SummaryMetric` の保存
- Backend: なし
- DB: なし（既存テーブルの集計クエリのみ。スキーマ変更なし）
- AI: なし（AIレスポンスの metrics に依存しない）
- Docs: 必要に応じて Domain、API契約、サマリー生成フォーマット仕様

## 未決事項

- ランキング表示件数の上限（上位5件などの具体値）
- 日次サマリーでもタグ集計を出すか
- AIが返す metrics を今後も併用するか、`tag_count` はクライアント集計で完全に上書きするか
- タグが未生成の日が含まれる期間で、集計の欠損をどう扱うか
