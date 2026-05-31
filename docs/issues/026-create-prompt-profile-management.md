# 026 PromptProfileを保存・選択できるようにする

## 目的

AIの返答方針を表すPromptProfileを保存し、ユーザが選択できるようにする。

## 背景

OpenAI Provider接続後、返答の温度感や人格を検証できるようにするため、PromptProfileの管理が必要になる。

## 関連ドキュメント

- `docs/spec/life_log_app_technical_design.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/ui-guidelines.md`

## 対象範囲

- PromptProfileのDomain Modelを定義する
- PromptProfileの保存先を決める
- 初期PromptProfileを用意する
- 設定画面からPromptProfileを選択できるようにする

## 対象外

- OpenAI Provider接続
- 複数端末同期
- PromptProfileのクラウド保存

## 実装タスク

- [ ] PromptProfileのDomain Modelを追加する
- [ ] 保存方式を決める
- [ ] 初期PromptProfileを追加する
- [ ] 選択中PromptProfileを保存する
- [ ] 設定画面にPromptProfile選択UIを追加する

## 受け入れ条件

- [ ] PromptProfileを選択できる
- [ ] アプリ再起動後も選択が維持される
- [ ] 初期PromptProfileが未設定時の既定値になる

## 確認方法

- 設定画面でPromptProfileを変更し、再起動後も維持されることを確認する

## 影響範囲

- UI: 設定画面
- Android: Domain / Data / Presentation
- Backend: なし
- DB: 必要に応じて保存先追加
- AI: PromptProfile選択
- Docs: Domain、技術設計

## 未決事項

- PromptProfileをRoomで持つか、DataStore相当の軽量設定で持つか
