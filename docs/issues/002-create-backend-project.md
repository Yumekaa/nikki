# 002 Lambda/CDKバックエンドの土台を作成する

## 目的

AndroidアプリからAI応答をバックエンド経由で呼び出せるようにするため、TypeScript / AWS Lambda / API Gateway / DynamoDB / CDKベースのバックエンド土台を作成する。

このイシューでは、AI API呼び出しや本格的なDynamoDBデータ設計は実装しない。以降のAPI実装に進めるための最小限のサーバーレス構成を整える。

## 背景

AndroidアプリにはAI APIキーを埋め込まない。AndroidアプリはAPI Gatewayを呼び、LambdaがAI APIやDynamoDBとの境界を担当する。

Backendは常駐サーバーではなく、リクエスト時に起動するLambda関数群として実装する。将来的にWebアプリを追加する場合も、同じAPI Gateway / Lambda / DynamoDBを利用する。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/api-contract.md`
- `docs/code-guidelines.md`
- `docs/testing.md`

## 対象範囲

- Backendプロジェクトを `backend/` 配下に作成する
- TypeScriptを使用する
- AWS CDKを使用する
- Lambda handlerの基本構成を用意する
- API Gatewayの基本構成を用意する
- DynamoDBテーブル定義の初期入口を用意する
- ヘルスチェック用の `GET /health` を用意する
- Backendの基本的なテスト実行環境を用意する
- Prettier / ESLintを実行できる状態にする
- 環境変数の扱い方針を最小限決める

## 対象外

- OpenAIなど外部AI APIの呼び出し
- `POST /ai/chat` の本実装
- `POST /ai/tags` の実装
- `POST /ai/summaries` の実装
- 本格的なDynamoDBテーブル設計
- Room同期APIの実装
- 認証
- デプロイ実行
- Androidアプリからの接続
- リモートGit操作・履歴改変

## 実装タスク

- [x] 既存のNestJSバックエンド方針を廃止し、Lambda/CDK構成へ置き換える
- [x] Backendプロジェクトを `backend/` 配下に作成する
- [x] TypeScript / CDKを有効にする
- [x] Node.js 22 LTS / pnpm / Voltaの固定を設定する
- [x] Lambda handlerの配置を作成する
- [x] `GET /health` 用のhandlerを作成する
- [x] API Gatewayで `GET /health` を定義する
- [x] DynamoDBテーブル定義の初期入口を作成する
- [x] Unit Testを実行できる状態にする
- [x] Prettierを実行できる状態にする
- [x] ESLintを実行できる状態にする
- [x] `.env.example` を用意する
- [x] 必要に応じて、実際のBackend構成を `docs/architecture.md` に反映する

## 受け入れ条件

- [x] Backendプロジェクトが `backend/` 配下に作成されている
- [x] NestJSではなくLambda/CDK構成になっている
- [x] CDK appとしてSynthできる
- [x] `GET /health` のLambda handlerをテストできる
- [x] API Gatewayで `GET /health` の定義がある
- [x] DynamoDBテーブル定義の初期入口がある
- [x] Unit Testを実行できる
- [x] Prettierを実行できる
- [x] ESLintを実行できる
- [x] AI APIキーやDB接続情報がコードに直書きされていない
- [x] このイシューではAI API呼び出し、Room同期、Android連携が実装されていない

## 確認方法

実装時に、実際のプロジェクト構成に合わせて以下を確認する。

- Backendプロジェクトを開ける
- 依存関係のインストールが成功する
- CDK synthが成功する
- `GET /health` handlerのUnit Testが成功する
- Prettierが成功する
- ESLintが成功する
- `.env.example` があり、実際の `.env` はGit管理対象外である

## 影響範囲

- UI: なし
- Android: なし
- Backend: Lambda handler、CDK stack、API Gateway、DynamoDB定義、テスト/Lint/Format設定
- DB: DynamoDBテーブル定義の初期入口
- AI: なし
- Docs: 実際のBackend構成が決まった場合、`docs/architecture.md` の更新が必要

## 未決事項

なし

## 確定事項

- Backendプロジェクト配置: `backend/`
- 言語: TypeScript
- ローカルNode.jsバージョン: `22 LTS`
- Lambda runtime: `nodejs22.x`
- 実行基盤: AWS Lambda
- API入口: API Gateway
- DB: DynamoDB
- IaC: AWS CDK
- パッケージマネージャー: pnpm
- ヘルスチェック用エンドポイント: `GET /health`
- 環境変数ファイル名: `.env`
- OpenAI APIキーなどの秘密情報は、ローカルでは `.env`、AWS上ではSSM Parameter StoreまたはSecrets Managerで扱う
- 初期BackendではAI API呼び出しを実装しない
- 初期BackendではRoom同期APIを実装しない
