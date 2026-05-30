# 012 `POST /ai/chat` のBackend API契約を実装する

## 目的

AndroidアプリがBackend経由でAIチャット応答を要求できるように、`POST /ai/chat` のLambda handler、DTO、レスポンス形式、API Gatewayルートを実装する。

## 背景

AndroidアプリにはAI APIキーを持たせない。初期BackendはAPI Gateway / LambdaでAI APIとの境界を作る。実際のOpenAI等の外部AI呼び出しは後続イシューで扱い、このイシューではAndroid連携を進められるAPI契約を固定する。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- `POST /ai/chat` のLambda handlerを追加する
- Request/Response DTOを型として定義する
- Request bodyの最小バリデーションを行う
- 共通エラー形式で失敗レスポンスを返す
- 外部AI呼び出しの代わりに、契約確認用のassistantメッセージを返す
- API Gatewayに `/ai/chat` のPOSTルートを追加する
- Unit Testを追加する

## 対象外

- OpenAIなど外部AI APIの呼び出し
- APIキーやSecrets Manager連携
- Androidからの接続
- assistant MessageのRoom保存
- 認証、レート制限

## 実装タスク

- [x] チャットAPIのDTOを追加する
- [x] 共通JSONレスポンスとAPIエラーレスポンスを追加する
- [x] `POST /ai/chat` handlerを追加する
- [x] API Gatewayに `/ai/chat` を追加する
- [x] Unit Testを追加する
- [x] Prettier、ESLint、TypeScript build、Unit Testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] 有効なRequest bodyで `200` と `role = "assistant"` のMessageが返る
- [x] Request bodyがない場合、`400` と `INVALID_REQUEST` が返る
- [x] JSONとして壊れたRequest bodyの場合、`400` と `INVALID_REQUEST` が返る
- [x] 必須フィールド不足の場合、`400` と `INVALID_REQUEST` が返る
- [x] API Gatewayに `POST /ai/chat` が定義されている
- [x] 外部AI APIキーを要求しない

## 確認方法

- Backend unit testを実行する
  - 実行済み: `pnpm test`
  - 結果: 成功
- Backend buildを実行する
  - 実行済み: `pnpm build`
  - 結果: 成功
- Backend lintを実行する
  - 実行済み: `pnpm lint`
  - 結果: 成功
- Backend format checkを実行する
  - 実行済み: `pnpm format:check`
  - 結果: 成功
- CDK synthを実行する
  - 実行済み: `pnpm synth`
  - 結果: 成功

## 影響範囲

- UI: なし
- Android: なし
- Backend: Lambda handler、DTO、API Gateway、テスト
- DB: なし
- AI: 外部AI呼び出しはまだなし
- Docs: イシューとロードマップ

## 未決事項

- 実際のAI provider、モデル、タイムアウト秒数は後続イシューで決める。
