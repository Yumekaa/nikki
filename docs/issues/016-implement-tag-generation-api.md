# 016 `POST /ai/tags` を実装する

## 目的

Backendに `POST /ai/tags` を追加し、Androidや後続処理がMessageから生成タグを受け取れるAPI契約を固定する。

## 背景

タグ生成は、ユーザの生ログを後から見返しやすくするための補助情報である。実際の外部AI provider呼び出しは後続で扱い、このイシューではAPI Gateway / Lambdaの入口、DTO、バリデーション、レスポンス形式を実装する。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- `POST /ai/tags` のLambda handlerを追加する
- Request/Response DTOを型として定義する
- Request bodyの最小バリデーションを行う
- 共通エラー形式で失敗レスポンスを返す
- 外部AI呼び出しの代わりに、契約確認用のタグを返す
- API Gatewayに `/ai/tags` のPOSTルートを追加する
- Unit Testを追加する

## 対象外

- OpenAIなど外部AI APIの呼び出し
- Androidからのタグ生成API呼び出し
- 生成タグのRoom保存
- タグ一覧・表示UI
- 認証、レート制限

## 実装タスク

- [x] タグ生成APIのDTOを追加する
- [x] `POST /ai/tags` handlerを追加する
- [x] API Gatewayに `/ai/tags` を追加する
- [x] Unit Testを追加する
- [x] Prettier、ESLint、TypeScript build、Unit Test、CDK synthを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] 有効なRequest bodyで `200` と `tags` 配列が返る
- [x] 返却タグに `name`、`normalizedName`、`messageIds`、`confidence` が含まれる
- [x] Request bodyがない場合、`400` と `INVALID_REQUEST` が返る
- [x] JSONとして壊れたRequest bodyの場合、`400` と `INVALID_REQUEST` が返る
- [x] 必須フィールド不足の場合、`400` と `INVALID_REQUEST` が返る
- [x] API Gatewayに `POST /ai/tags` が定義されている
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

- 実際のタグ生成プロンプト、タグ数、信頼度の扱いは外部AI provider接続時に調整する。
