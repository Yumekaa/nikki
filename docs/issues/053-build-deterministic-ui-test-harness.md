# 053 決定的なAndroid UIテスト基盤を作る

## 目的

実時刻、実DB、実ネットワーク、アニメーション待ちへ依存せず、主要画面と操作を安定して検証できるUIテスト基盤を作る。

## 背景

Compose UI Test依存はあるが、実質的なUIテストは存在しない。RPG UI刷新では多数の共通部品と画面を変更するため、見た目の変更中にも既存機能を守れる決定的なテストが必要になる。

## 関連ドキュメント

- `docs/testing.md`
- `docs/code-guidelines.md`
- `docs/worklog/2026-06-27-android-ui-structure-audit.md`
- `docs/issues/050-extract-android-app-composition-root.md`
- `docs/issues/051-stabilize-presentation-state-and-usecases.md`
- `docs/issues/052-split-compose-feature-structure.md`

## 対象範囲

- Fake ContainerまたはStateless Screenで固定状態を供給する
- 主要画面と主要操作に安定したSemanticsを定義する
- 4タブの移動、入力、返信不要、履歴詳細、サマリー詳細をUI Testする
- Empty、Loading、Success、Error状態をUI Testする
- アニメーションと時刻をテストから制御する
- 外部サービスを通るSmoke TestとUI回帰テストを分離する
- UIテストの命名、待機、selectorルールを`docs/testing.md`へ定義する

## 対象外

- 実AWS、実OpenAIを使う自動E2Eテスト
- 全ピクセルのスクリーンショット比較
- CI導入
- RPGデザインの実装
- デプロイ

## 実装タスク

- [ ] UI Test用の固定データとFake依存を用意する
- [ ] 画面・主要操作のSemantics契約を定義する
- [ ] 4タブの遷移テストを追加する
- [ ] 今日画面の入力・送信・返信不要テストを追加する
- [ ] 履歴一覧・詳細テストを追加する
- [ ] サマリー一覧・詳細テストを追加する
- [ ] Empty、Loading、Success、Error状態テストを追加する
- [ ] アニメーションをテストクロックで制御する
- [ ] 外部サービスSmoke Testを手動確認として文書化する
- [ ] UI Testを複数回実行し、結果が安定することを確認する
- [ ] `docs/testing.md`を更新する

## 受け入れ条件

- [ ] UIテストが実時刻と実ネットワークへ依存しない
- [ ] テキスト変更だけで主要導線のテストが壊れない
- [ ] 4タブと一覧・詳細の導線を自動確認できる
- [ ] Empty、Loading、Success、Errorを自動確認できる
- [ ] テスト内で任意のsleepを使用していない
- [ ] UI Testを連続実行して失敗が発生しない
- [ ] 外部サービス確認がUI回帰テストから分離されている
- [ ] ユーザがテスト対象と対象外を確認・承認している

## 確認方法

1. Android UI Testを連続10回実行する
2. テストで実ネットワーク・実AWSへアクセスしていないことを確認する
3. 端末時刻を変えずに日付状態を固定できることを確認する
4. Loadingアニメーション中でもテストが待ち時間で不安定にならないことを確認する
5. 手動Smoke Test手順だけが外部サービスを使用することを確認する

## 影響範囲

- UI: Semantics、testTag
- Android: test source、Fake依存、必要最小限のテスト補助
- Backend: なし
- DB: UI回帰テストではFakeを使用
- AI: UI回帰テストではFakeを使用
- Docs: Testing

## 未決事項

- スクリーンショットテストをRPGデザインシステム実装時に追加するか
- UI Testの10回連続実行をローカルスクリプト化するか
