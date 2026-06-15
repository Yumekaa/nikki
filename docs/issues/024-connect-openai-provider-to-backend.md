# 024 OpenAI ProviderをBackendへ接続する

## 目的

`POST /ai/chat` の契約確認用の仮応答を、OpenAI APIを呼び出す実応答へ置き換える。

AndroidアプリにOpenAI APIキーを持たせず、API Gateway / Lambda経由でAI応答を取得できる状態にする。

## 背景

現在のBackendは `POST /ai/chat` のAPI契約を満たすため、最新のユーザ発言に `ログを受け取りました: ...` を付けて返す仮実装になっている。

AndroidからAWS上のLambdaへ到達する疎通は確認できたため、次に実際のAI応答を検証できるようにする。

秘密情報はAWS Systems Manager Parameter Storeの `SecureString` として保存する。OpenAI APIキーはAndroid、Git管理ファイル、Lambdaのコードには埋め込まない。

## 関連ドキュメント

- `docs/spec/life_log_app_technical_design.md`
- `docs/architecture.md`
- `docs/api-contract.md`
- `docs/deployment.md`
- `docs/testing.md`

## 対象範囲

- `POST /ai/chat` からOpenAI APIを呼び出すProviderを追加する
- OpenAI APIキーをSSM Parameter Storeの `SecureString` から取得する
- CDKでChatFunctionに必要なSSM読み取り権限を付与する
- ChatFunctionの環境変数でSSM parameter名とOpenAI modelを渡す
- AI providerエラーを既存のAPIエラー形式へ変換する
- Backend単体テストを追加・更新する
- デプロイ後、Androidから実際のAI応答を受け取れることを確認する

## 対象外

- `POST /ai/tags` のOpenAI接続
- `POST /ai/summaries` の実装
- PromptProfile管理UI
- ユーザーごとの認証
- API Gatewayの認証・レート制限
- DynamoDB同期

## 実装タスク

- [x] SSM parameter名を決める
- [x] SSM `SecureString` 作成手順を `docs/deployment.md` に残す
- [x] OpenAI Providerの配置を `backend/src/providers` に追加する
- [x] SSMからOpenAI APIキーを読む処理を追加する
- [x] ChatFunctionからProviderを呼び出す
- [x] CDKでChatFunctionへ `ssm:GetParameter` 権限を付与する
- [x] ChatFunctionへ `OPENAI_API_KEY_PARAMETER_NAME` と `OPENAI_MODEL` を設定する
- [x] OpenAI API失敗時に `AI_PROVIDER_ERROR` または `AI_TIMEOUT` を返す
- [x] Backend unit testを追加・更新する
- [x] `pnpm lint`、`pnpm build`、`pnpm test`、`pnpm synth` を実行する
- [x] CDK deploy後にAndroidから本物のAI応答を確認する

## 受け入れ条件

- [x] OpenAI APIキーがGit管理ファイル、Android、Lambdaコードに直書きされていない
- [x] OpenAI APIキーがSSM Parameter Storeの `SecureString` から取得される
- [x] `POST /ai/chat` がOpenAI APIの応答本文を `assistant` Messageとして返す
- [x] OpenAI APIエラー時、共通エラー形式でレスポンスが返る
- [x] OpenAI APIエラー時もAndroid側のユーザ発言保存仕様を壊さない
- [x] CDK synth結果にChatFunctionのSSM読み取り権限が含まれる
- [x] Androidから返信不要OFFで送信したとき、仮文言ではないAI応答が保存・表示される

## 確認方法

1. SSM Parameter StoreにOpenAI APIキーを `SecureString` として登録する
2. `backend` で `pnpm lint`、`pnpm build`、`pnpm test`、`pnpm synth` を実行する
3. `pnpm cdk diff` でChatFunctionのSSM読み取り権限を確認する
4. `pnpm cdk deploy` する
5. `GET /health` が引き続き成功することを確認する
6. Androidで返信不要OFFのメッセージを送信し、OpenAI由来の応答が返ることを確認する

## 影響範囲

- UI: なし
- Android: なし
- Backend: `POST /ai/chat` の内部実装
- DB: なし
- AI: OpenAI API呼び出し、SSMでのAPIキー管理
- Docs: SSM設定手順、デプロイ手順

## 実装結果

- OpenAI APIキーのSSM parameter名は `/nikki/dev/openai/api-key` とする
- ChatFunctionの初期modelは `gpt-5.4-mini` とする
- ChatFunctionのtimeoutは15秒のままとする
- OpenAI API呼び出し側のtimeoutは12秒とする
- SSM Parameter StoreのOpenAI APIキーは、ChatFunctionと同じ `ap-northeast-1` に作成する
- 2026-06-15にAndroidエミュレーターから返信不要OFFで送信し、OpenAI由来の応答が保存・表示されることを確認した

## 未決事項

- 初期プロンプト本文の最終文言
