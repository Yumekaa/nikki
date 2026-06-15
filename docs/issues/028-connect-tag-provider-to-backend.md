# 028 タグ生成ProviderをBackendへ接続する

## 目的

`POST /ai/tags` の契約確認用の仮タグを、OpenAI APIを呼び出す実タグ生成へ置き換える。

## 背景

現在の `POST /ai/tags` はAPI契約確認のため、固定的に `#ログ` を返す仮実装である。

タグは、ユーザがあとで履歴やサマリーを見返すときの手がかりになる。タグ生成ボタンを作る前に、Backend側で実際にログ内容からタグを生成できる状態にする。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/testing.md`

## 対象範囲

- `POST /ai/tags` からOpenAI APIを呼び出すProviderを追加する
- OpenAI APIキー取得は既存のSSM Parameter Store実装を再利用する
- タグ生成用のプロンプトをBackendに追加する
- 既存タグ候補を参照し、できるだけ既存タグを再利用する生成方針にする
- OpenAI応答を `GeneratedTagDto[]` へ変換する
- タグ生成失敗時に共通エラー形式を返す
- Backend単体テストを追加・更新する

## 対象外

- Androidからタグ生成APIを呼ぶUI
- 生成タグのRoom保存処理の変更
- サマリー生成との連動
- タグ編集UI
- タグ信頼度のRoom保存

## 実装タスク

- [x] タグ生成Providerの配置を決める
- [x] タグ生成用system promptを定義する
- [x] 既存タグ候補を優先し、新規タグ最大3個までにするルールをpromptへ反映する
- [x] OpenAI応答のJSON schemaまたはパース方針を決める
- [x] `POST /ai/tags` handlerからProviderを呼ぶ
- [x] AI providerエラーを共通エラー形式へ変換する
- [x] Backend unit testを追加・更新する
- [x] `pnpm format:check`、`pnpm lint`、`pnpm build`、`pnpm test` を実行する

## 受け入れ条件

- [x] 有効な `POST /ai/tags` リクエストで、ログ内容に応じたタグ候補が返る
- [x] 返却タグに `name`、`normalizedName`、`messageIds`、`confidence` が含まれる
- [x] 既存タグ候補がある場合、意味が合うものは既存タグ名で返る
- [x] 1回の生成で新規タグ相当のタグが最大3個に抑えられる
- [x] OpenAI APIキーがコードやAndroidに直書きされない
- [x] OpenAI API失敗時、共通エラー形式でレスポンスが返る
- [x] 既存のAPI契約テストが通る

## 確認方法

1. `backend` で `pnpm format:check`、`pnpm lint`、`pnpm build`、`pnpm test` を実行する
   - 実行済み: `pnpm format:check`
   - 実行済み: `pnpm lint`
   - 実行済み: `pnpm build`
   - 実行済み: `pnpm test`
   - 結果: 成功
2. デプロイ後、手動で `POST /ai/tags` を呼び、固定 `#ログ` ではないタグが返ることを確認する
   - 未実行: デプロイはユーザーが手動で行う

## 影響範囲

- UI: なし
- Android: なし
- Backend: `POST /ai/tags`
- DB: なし
- AI: OpenAIタグ生成
- Docs: API契約、技術設計

## 未決事項

- タグ名に `#` を含めるかBackendで正規化するか
- confidenceの算出方針
- 既存タグ候補が空の場合の初期タグ生成方針
