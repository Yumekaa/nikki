# 035 AIサマリー生成APIを実装する

## 目的

Backendに `POST /ai/summaries` を実装し、日次・週次・月次サマリーをOpenAI APIで生成できるようにする。

## 背景

既存のサマリー生成UseCaseは、対象期間判定、重複生成防止、Room保存の土台として実装されたものであり、AIによる外部視点や意外性のあるサマリーはまだ生成していない。

このアプリのサマリーは、事務的な要約ではなく、ユーザーが後から読み返して面白い「生活の編集版」である。`docs/spec/summary_generation_format.md` を単一情報源として、AIが日次・週次・月次それぞれの役割に沿ったサマリーを生成する。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/deployment.md`
- `docs/testing.md`
- `docs/spec/life_log_app_spec.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/spec/summary_generation_format.md`
- `docs/issues/034-extend-summary-db-for-ai-sections.md`

## 対象範囲

- Backend DTOを追加する
- `POST /ai/summaries` handlerを追加する
- OpenAI summary providerを追加する
- 日次・週次・月次でプロンプトを切り替える
- `docs/spec/summary_generation_format.md` の生成ルールをプロンプトへ反映する
- 過去サマリー参照をリクエストで受け取れるようにする
- AI生返答とパース後サマリーをCloudWatchへ出力する
- CDKにSummariesFunctionとAPI Gateway routeを追加する
- SummariesFunctionにOpenAI APIキー用の環境変数/IAM権限を付与する
- TagsFunctionにもOpenAI APIキー用の環境変数/IAM権限が必要か確認し、不足していれば補う
- Backend unit testを追加・更新する
- 関連ドキュメントを更新する

## 対象外

- Androidからの `/ai/summaries` 呼び出し
- Room schema拡張
- サマリー詳細UIのデザイン完成
- 自動生成トリガー
- デプロイ実行

## 実装タスク

- [x] Summary generation request/response DTOを追加する
- [x] Summary handlerを追加する
- [x] OpenAI summary providerを追加する
- [x] 日次・週次・月次のプロンプトを実装する
- [x] AIレスポンスをJSONとしてパースする
- [x] AI生返答とパース後サマリーをログ出力する
- [x] CDKにSummariesFunctionと `/ai/summaries` routeを追加する
- [x] OpenAI APIキー参照に必要な環境変数/IAM権限を付与する
- [x] Backend unit testを追加・更新する
- [x] 関連ドキュメントを更新する

## 受け入れ条件

- [x] `POST /ai/summaries` が日次サマリーを生成できる
- [x] `POST /ai/summaries` が週次サマリーを生成できる
- [x] `POST /ai/summaries` が月次サマリーを生成できる
- [x] サマリー種別ごとに `docs/spec/summary_generation_format.md` に沿った構成になる
- [x] AIコメントが必ず返る
- [x] AI生返答とパース後サマリーをCloudWatchで確認できる実装になっている
- [x] Backend unit testが成功する
- [ ] ユーザがAPI生成結果を確認し、承認する

## 確認方法

1. Backend unit testを実行する
2. `pnpm synth` でCDK差分を確認できる状態にする
3. ユーザが手動デプロイ後、`POST /ai/summaries` を実行する
4. CloudWatchでAI生返答とパース後サマリーを確認する
5. ユーザが生成内容を確認し、承認する

## 影響範囲

- UI: なし
- Android: なし
- Backend: Summary handler / OpenAI provider / CDK
- DB: なし
- AI: サマリー生成
- Docs: API契約、デプロイ、サマリー生成フォーマット、技術設計

## 未決事項

- 成功時ログにAI生返答をどの程度そのまま残すか。初期は個人開発の検証優先で残し、将来公開や複数ユーザ化する場合はマスキング方針を見直す。
