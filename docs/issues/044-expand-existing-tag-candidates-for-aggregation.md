# 044 タグ生成時の既存タグ供給を集計向けに広げる

## 目的

タグ生成時にBackendへ渡す `existingTags` の供給範囲を広げ、`043` の「既存タグ再利用を最優先」が実際に機能するようにする。

十分な既存トピック語彙をAIに見せることで、同義の新規タグが乱立せず、他日のログとタグが重複し、集計できる状態にする。

## 背景

現在のAndroid実装は、タグ生成時に「生成対象日を含む直近14日間に付与されたタグを種類ごとに集計し、付与回数の多い順に上位10種類だけ」を `existingTags` として渡している。

- 集計対象期間: 生成対象日 `D` の `D-13日` 〜 `D`（両端含む14日間）
- 集計単位: 期間内で各タグが紐づいたMessage件数（付与回数）
- 並び順: 付与回数の多い順 → 最終使用日の新しい順 → タグ名昇順
- 件数制限: 上位10種類

定数は以下に定義されている。

- `TAG_CANDIDATE_LOOKBACK_DAYS = 14L`（`DateHistoryViewModel`）
- `EXISTING_TAG_CANDIDATE_LIMIT = 10`（`DateHistoryViewModel`）

この範囲では、以下の理由で集計に必要なタグの重複が起きにくい。

- 14日より前から続くトピックタグが、直近14日に出ていなければ候補から漏れ、AIに既存タグとして見えない
- 安定トピックが10種類を超えると、11位以下が毎回見えず再利用が効かない
- 付与回数順のみのため、たまにしか出ないが重要なトピックが常に圏外になる

その結果、既存タグと同義の新規タグが作られ、他日と重複しない。

## 関連ドキュメント

- `docs/domain.md`
- `docs/api-contract.md`
- `docs/testing.md`
- `docs/issues/029-generate-tags-from-history-screen.md`
- `docs/issues/033-improve-tag-generation-quality-and-logging.md`
- `docs/issues/043-rework-tag-generation-for-aggregation.md`

## 対象範囲

- タグ生成時に渡す `existingTags` の取得範囲を集計向けに広げる
  - 集計対象期間を広げる（例: 全期間、または直近90日）
  - 取得件数の上限を増やす（例: 上位30〜50件）
  - 並び順を、集計に有効な既存トピックが優先されるよう見直す
- `DateHistoryViewModel` の `TAG_CANDIDATE_LOOKBACK_DAYS`・`EXISTING_TAG_CANDIDATE_LIMIT` などの定数を見直す
- 必要に応じて `RoomTagRepository` / `TagDao` の `findExistingTagCandidates` の期間・件数・並び順を調整する
- Android unit testを追加・更新する
- 取得範囲が変わったことを `docs/api-contract.md` の「`existingTags` の取得件数や選び方」の記述へ反映する

## 対象外

- Backendのタグ生成プロンプト・Few-shot例 → `043` で対応する
- タグ語彙の固定リスト化
- タグ編集UI・既存タグのマージ・削除
- `existingTags` をBackendへ渡すリクエスト形式（DTO）の変更
- デプロイ実行

## 実装タスク

- [ ] 集計向けの `existingTags` 取得期間を決めて実装する
- [ ] 取得件数の上限を決めて実装する
- [ ] 並び順を集計向けに見直す
- [ ] 関連する定数を更新する
- [ ] 必要なら `TagDao` のクエリを調整する
- [ ] Android unit testを追加・更新する
- [ ] `docs/api-contract.md` の取得方針の記述を更新する

## 受け入れ条件

- [ ] 14日より前から使っている安定トピックタグが `existingTags` に含まれる
- [ ] 安定トピックが10種類を超えても、主要なトピックが `existingTags` に含まれる
- [ ] 既存タグが十分に渡ることで、同義の新規タグが作られにくくなる（`043` と組み合わせて確認）
- [ ] Android unit testが成功する

## 確認方法

1. Android unit testを実行する
2. 複数日にわたってタグが付いたデータで、生成対象日の `existingTags` に過去の安定トピックが含まれることを確認する
3. `043` と組み合わせ、実機で過去に使ったトピックタグが再利用され、新規が乱立しないことを確認する

## 影響範囲

- UI: なし
- Android: `DateHistoryViewModel`、必要に応じて `RoomTagRepository` / `TagDao`
- Backend: なし
- DB: なし（クエリ条件の調整のみ。スキーマ変更なし）
- AI: なし（渡す既存タグの範囲のみ変わる）
- Docs: API契約の `existingTags` 取得方針

## 未決事項

- 集計対象期間を「全期間」にするか「直近90日」などの窓にするか
- 取得件数の上限を何件にするか（トークンコストと再利用効果のバランス）
- 並び順に最終使用日や直近の頻度をどの程度重み付けするか
