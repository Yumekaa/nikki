# 033 同期用フィールドを確認・整備する

## 目的

将来のサーバー同期に備えて、Room EntityとDomain Modelの同期用フィールドを確認・整備する。

## 背景

初期データの正本はAndroid端末内Roomだが、将来的にはDynamoDBとの同期を行う。同期API設計前に、ローカル側の同期状態を扱えるか確認する。

## 関連ドキュメント

- `docs/domain.md`
- `docs/architecture.md`
- `docs/spec/life_log_app_technical_design.md`

## 対象範囲

- 主要Entityの同期状態フィールドを確認する
- 不足している同期用フィールドを追加する
- MapperとRepositoryの扱いを整える

## 対象外

- Backend同期API
- DynamoDB保存実装
- 複数端末競合解決

## 実装タスク

- [ ] DailyThread、Message、Tag、Summary、SummaryMetricの同期用フィールドを確認する
- [ ] 不足フィールドを追加する
- [ ] Mapperを更新する
- [ ] Room migrationまたは開発中DBリセット方針を決める
- [ ] テストを追加する

## 受け入れ条件

- [ ] 主要Entityが同期状態を表せる
- [ ] 既存保存・表示が壊れない
- [ ] 同期API設計に進める状態になっている

## 確認方法

- Android unit test / Room testを実行する

## 影響範囲

- UI: なし
- Android: Room / Domain / Data
- Backend: なし
- DB: Room schema
- AI: なし
- Docs: Domain、技術設計

## 未決事項

- MVP中のRoom migration運用
