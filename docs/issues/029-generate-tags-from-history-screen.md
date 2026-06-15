# 029 履歴画面から日付別タグ生成できるようにする

## 目的

履歴画面から、特定の日付のログに対してタグ生成を手動実行し、生成結果を画面上で確認できるようにする。

## 背景

タグ生成は自動で裏側に隠すより、まずはユーザが明示的に生成できる状態にした方が検証しやすい。

現在はRoomに保存済みタグを履歴画面へ表示できるが、通常利用中にタグ生成APIを呼び、結果をRoomへ保存する導線がない。

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/api-contract.md`
- `docs/domain.md`
- `docs/architecture.md`
- `docs/testing.md`

## 対象範囲

- Androidにタグ生成Remote Repositoryを追加する
- 履歴画面の日付詳細からタグ生成を実行できるようにする
- 対象日のMessageを `POST /ai/tags` へ送る
- 既存タグ候補として、頻出タグや最近使ったタグを `POST /ai/tags` へ送る
- 生成タグをRoomへ保存する
- 生成中、成功、対象なし、失敗を画面に表示する
- 保存済みタグを生成後に画面へ反映する

## 対象外

- タグ編集UI
- タグ削除UI
- 履歴一覧からの一括タグ生成
- サマリー生成との連動
- 5日制限の一括生成

## 実装タスク

- [ ] `TagGenerationRepository` のDomain interfaceを追加する
- [ ] `RemoteTagGenerationRepository` を追加する
- [ ] 履歴詳細UIにタグ表示とタグ生成ボタンを追加する
- [ ] `DateHistoryViewModel` から対象日のMessageでタグ生成を呼ぶ
- [ ] 既存タグ候補を取得してタグ生成APIへ渡す
- [ ] 生成タグを `TagRepository.saveGeneratedTags` で保存する
- [ ] 生成状態を `DateHistoryUiState` に追加する
- [ ] Android unit testを追加・更新する

## 受け入れ条件

- [ ] 履歴詳細で日付単位のタグ生成ボタンを押せる
- [ ] 生成中であることが画面上で分かる
- [ ] 生成成功後、保存済みタグが履歴画面に表示される
- [ ] タグ生成APIへ既存タグ候補が渡される
- [ ] 対象日のMessageがない場合は生成しない
- [ ] 生成失敗時も既存ログや既存タグが失われない
- [ ] 同じタグや紐づけが重複保存されない

## 確認方法

1. Android unit testを実行する
2. アプリで履歴詳細を開き、タグ生成ボタンを押す
3. 生成されたタグが履歴詳細と履歴一覧に表示されることを確認する

## 影響範囲

- UI: 履歴詳細
- Android: History Presentation / Tag remote repository / Room tag保存
- Backend: 既存 `POST /ai/tags` を利用
- DB: tags / message_tags
- AI: タグ生成API呼び出し
- Docs: 必要に応じてUIガイド、API契約

## 未決事項

- 生成済み判定を「タグが1つでもある日」とするか「Message単位で未タグがある日」とするか
- タグ生成ボタンを履歴一覧にも出すか
- 既存タグ候補を頻出上位、最近使用、または両方から何件送るか
