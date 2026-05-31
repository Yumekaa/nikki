# 017 生成タグをRoomに保存する

## 目的

AIで生成されたタグをRoomの `tags` / `message_tags` に保存し、Messageと紐づけて後から参照できるようにする。

## 背景

タグは生ログを変更せずに、後から見返しやすくするための解釈・エンタメ層のデータである。既存Roomスキーマには `TagEntity` と `MessageTagEntity` があるため、このイシューでは生成タグ結果を保存するRepositoryを実装する。

## 関連ドキュメント

- `docs/domain.md`
- `docs/architecture.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- 生成タグのDomain Modelを追加する
- 生成タグ保存用Repositoryインターフェースを追加する
- Room実装でTagを作成または再利用する
- MessageとTagの紐づけを保存する
- 同じタグや同じ紐づけを重複保存しない
- Unit Testを追加する

## 対象外

- Androidから `POST /ai/tags` を呼ぶ処理
- タグ表示UI
- タグ削除・編集
- タグ信頼度のRoom保存
- 外部AI APIの呼び出し

## 実装タスク

- [x] 生成タグのDomain Modelを追加する
- [x] Tag保存用のDAOメソッドを追加する
- [x] MessageTag保存用のDAOメソッドを追加する
- [x] TagRepositoryとRoom実装を追加する
- [x] Unit Testを追加する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] 生成タグの `name` がRoomの `tags` に保存される
- [x] 既存の同名Tagがある場合は再利用される
- [x] 生成タグの `messageIds` に従って `message_tags` が保存される
- [x] 同じMessageとTagの紐づけを重複保存しない
- [x] 生ログMessage本文は変更されない
- [x] このイシューではタグ信頼度をRoomへ保存しない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: なし
- Android: Domain Model、Repository、Room DAO、Unit Test
- Backend: なし
- DB: スキーマ変更なし
- AI: 生成結果保存のみ
- Docs: イシューとロードマップ

## 未決事項

- タグ信頼度を保存対象にするかは、表示や再生成判断が必要になった時点で検討する。
