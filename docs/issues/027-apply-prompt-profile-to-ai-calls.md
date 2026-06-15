# 027 AI呼び出しでPromptProfileを使う

## 目的

選択中のPromptProfileをAI呼び出しに反映し、AI応答の方針を切り替えられるようにする。

## 背景

PromptProfileを保存・選択できるようになった後、`POST /ai/chat` の `promptProfileId` とBackend側のプロンプト生成を接続する。

## 関連ドキュメント

- `docs/spec/life_log_app_technical_design.md`
- `docs/api-contract.md`
- `docs/architecture.md`

## 対象範囲

- Androidから選択中PromptProfile IDを `POST /ai/chat` に渡す
- BackendでPromptProfile IDに応じたプロンプトを選ぶ
- 未知のPromptProfile IDを安全に扱う

## 対象外

- PromptProfile管理UI
- タグ生成・サマリー生成へのPromptProfile適用
- Backend側のPromptProfile永続化

## 実装タスク

- [x] AndroidのAIチャットリクエストへ選択中PromptProfile IDを反映する
- [x] BackendにPromptProfile定義を追加する
- [x] ChatFunctionでPromptProfileに応じたプロンプトを作る
- [x] 未知ID時の既定値またはエラー方針を決める
- [x] テストを追加する

## 受け入れ条件

- [x] 選択中PromptProfile IDがBackendへ送られる
- [x] BackendがPromptProfileに応じたプロンプトを使う
- [x] 未知IDでも安全に失敗または既定値へフォールバックする

## 確認方法

- 異なるPromptProfileを選択して送信し、返答方針が変わることを確認する

## 影響範囲

- UI: なし
- Android: AIチャットリクエスト生成
- Backend: PromptProfile選択、OpenAI prompt
- DB: なし
- AI: プロンプト適用
- Docs: API契約、技術設計

## 未決事項

- なし

## 実装結果

- Androidは選択中のチャット用PromptProfile IDを `POST /ai/chat` の `promptProfileId` として送る
- Androidは設定画面で編集したSystem Prompt本文を `POST /ai/chat` の `systemPrompt` として送る
- Backendは `systemPrompt` を基本方針として使い、`promptProfileId` に応じた口調Instructionを加えてOpenAI system promptを組み立てる
- 未知IDは `chat-friendly-default` へフォールバックする
