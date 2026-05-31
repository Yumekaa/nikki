# 030 RoomからサーバーDBへデータを送る初期同期を実装する

## 目的

Room内の未同期データをBackendへ送信し、DynamoDBへ保存する初期同期Pushを実装する。

## 背景

同期API契約が定まった後、まずはAndroidからサーバーへデータを送る一方向同期を実装する。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/domain.md`
- `docs/testing.md`

## 対象範囲

- Backendに `POST /sync/push` handlerを追加する
- DynamoDB repositoryを追加する
- Androidから未同期データを送信する
- 成功時にRoomの同期状態を更新する

## 対象外

- `GET /sync/pull`
- 複数端末競合解決
- 認証基盤
- 自動バックグラウンド同期

## 実装タスク

- [ ] Backend handlerを追加する
- [ ] DynamoDB repositoryを追加する
- [ ] CDKでLambdaにDynamoDB権限を付与する
- [ ] Android remote repositoryを追加する
- [ ] Push成功時の同期状態更新を実装する
- [ ] テストを追加する

## 受け入れ条件

- [ ] 未同期データをBackendへ送信できる
- [ ] BackendがDynamoDBへ保存できる
- [ ] 成功したデータの同期状態が更新される
- [ ] 失敗時にローカルデータが失われない

## 確認方法

- Androidから同期操作を実行し、DynamoDBにデータが保存されることを確認する

## 影響範囲

- UI: 必要に応じて同期操作
- Android: Data / Repository / Room
- Backend: Sync API / DynamoDB repository
- DB: DynamoDB
- AI: なし
- Docs: API契約、Architecture

## 未決事項

- 手動同期UIをこのイシューに含めるか
