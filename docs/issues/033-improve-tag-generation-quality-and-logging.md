# 033 タグ生成品質とログを改善する

## 目的

AIタグ生成で `#ログ` のような汎用タグを返さず、あとから見返す手がかりになる具体的なタグを生成できるようにする。

また、AIからの生返答、パース後のタグ、Androidへ返す最終タグをCloudWatchで追跡できるようにする。

## 背景

タグは、履歴やサマリーを後から探すための楽しい手がかりである。現在は `existingTags` をBackendへ渡す契約と実装があるが、タグ生成プロンプトが弱く、`#ログ` のような情報量のないタグが生成される可能性がある。

タグ生成はAI処理なので、生成結果が期待とズレたときに原因を追えるログも必要である。

## 関連ドキュメント

- `docs/domain.md`
- `docs/api-contract.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/testing.md`
- `docs/issues/028-connect-tag-provider-to-backend.md`
- `docs/issues/029-generate-tags-from-history-screen.md`

## 対象範囲

- タグ生成プロンプトを改善する
- 汎用タグの禁止ルールを明文化する
- `existingTags` の再利用方針をプロンプトに反映する
- OpenAIから返った生JSONをCloudWatchへ出力する
- 正規化後にAndroidへ返すタグをCloudWatchへ出力する
- `requestId`, `logDate`, `promptProfileId`, `model` をログへ含める
- Backend unit testを追加・更新する
- 必要に応じて `docs/domain.md` と `docs/api-contract.md` のタグ生成仕様を補強する

## 対象外

- タグ編集UI
- 既存タグの一括修正
- タグ削除機能
- サマリー生成ロジックの変更
- デプロイ実行

## 実装タスク

- [x] 禁止する汎用タグを定義する
- [x] 具体物、出来事、場所、感情、困りごと、成果、面白い固有語を優先するプロンプトにする
- [x] `existingTags` は再利用するが、汎用すぎる既存タグは無理に使わないルールを入れる
- [x] OpenAI生返答をログ出力する
- [x] 正規化後タグをログ出力する
- [x] タグ生成成功時のログが個人情報を過剰に含まないか確認する
- [x] Backend unit testを追加・更新する
- [x] 関連ドキュメントを更新する

## 受け入れ条件

- [x] `#ログ`, `#日記`, `#記録`, `#メモ`, `#今日`, `#雑記`, `#感想`, `#出来事` のような汎用タグが返らない
- [x] 本文に具体物が含まれる場合、具体物がタグ候補として優先される
- [x] 本文に困りごとや感情が含まれる場合、後から探せる粒度のタグになる
- [x] `existingTags` がBackendプロンプトに渡り、再利用候補として扱われる
- [ ] CloudWatchでAI生返答と最終生成タグを確認できる
- [x] Backend unit testが成功する
- [ ] ユーザが実機でタグ生成結果を確認し、承認する

## 確認方法

1. Backend unit testを実行する
2. タグ生成APIを実行し、CloudWatchでAI生返答と最終生成タグを確認する
3. 実機でタグ生成し、`#ログ` のような汎用タグではなく具体的なタグが生成されることを確認する
4. ユーザが生成結果を確認し、承認する

## 影響範囲

- UI: なし
- Android: なし
- Backend: Tags provider / Tags handler
- DB: なし
- AI: タグ生成プロンプト、AIレスポンスログ
- Docs: Domain、API契約、必要に応じて技術設計

## 未決事項

- 成功時ログにAI生返答をどの程度そのまま残すか。初期は個人開発の検証優先で残し、将来公開や複数ユーザ化する場合はマスキング方針を見直す。
