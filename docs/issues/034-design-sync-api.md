# 034 `POST /sync/push` と `GET /sync/pull` を設計する

## 目的

AndroidのRoomデータを将来DynamoDBへ同期するためのAPI契約を設計する。

## 背景

初期データの正本はRoomだが、将来的にはDynamoDBをサーバー側保存先にする。実装前にAPI契約、競合、削除、同期状態の扱いを決める。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/domain.md`

## 対象範囲

- `POST /sync/push` のリクエスト・レスポンスを設計する
- `GET /sync/pull` のリクエスト・レスポンスを設計する
- 同期対象データを定義する
- 競合・削除・失敗時の基本方針を決める

## 対象外

- Sync APIの実装
- 認証基盤
- 本格的な競合解決UI

## 実装タスク

- [ ] 同期対象Entityを整理する
- [ ] Push API契約を `docs/api-contract.md` に追加する
- [ ] Pull API契約を `docs/api-contract.md` に追加する
- [ ] エラー形式とリトライ方針を決める
- [ ] DynamoDBキー設計の初期案を `docs/architecture.md` に追加する

## 受け入れ条件

- [ ] Sync APIのリクエスト・レスポンス例がある
- [ ] 削除済みデータの扱いが決まっている
- [ ] Android側の実装に進める粒度になっている

## 確認方法

- API契約を読み、Android実装タスクを分解できることを確認する

## 影響範囲

- UI: なし
- Android: 将来同期
- Backend: Sync API設計
- DB: DynamoDB設計
- AI: なし
- Docs: API契約、Architecture

## 未決事項

- 認証を入れるタイミング
