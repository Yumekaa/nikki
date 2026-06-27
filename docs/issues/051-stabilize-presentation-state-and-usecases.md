# 051 Presentation状態とUseCase境界を安定化する

## 目的

チャット、タグ、サマリーの非同期状態を型で安全に表現し、ViewModelへ入り込んだユースケース相当の処理をDomainへ移す。

ViewModelを表示状態とイベント処理へ集中させ、実時刻・実通信へ依存しないUnit Testを書ける状態にする。

## 背景

現在の生成状態は複数Booleanとmessageで表現され、不正な組み合わせを作れる。さらに、チャット送信とAI応答保存、タグ生成対象判定と保存処理がViewModel内にあり、状態遷移のテストが難しい。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/worklog/2026-06-27-android-ui-structure-audit.md`

## 対象範囲

- 非同期操作状態を`Idle / Loading / Success / Error`で表現する
- チャット送信とAI応答保存をUseCaseへ移す
- 単日タグ生成と直近未生成タグ一括生成をUseCaseへ移す
- ViewModelをUiState更新とイベント受付へ集中させる
- 現在時刻とlogDate計算を注入可能にする
- 監査で見つけた日付、AI接続未設定、状態残留のリスクをテストする
- サマリー3種類の重複した状態更新を整理する

## 対象外

- UIデザイン変更
- Repository実装の全面変更
- サマリー生成ルールの変更
- API契約、Room schemaの変更
- デプロイ

## 実装タスク

- [x] 共通または機能別のsealed Operation Stateを定義する
- [x] チャット送信UseCaseを追加する
- [x] 単日タグ生成UseCaseを追加する
- [x] 直近未生成タグ一括生成UseCaseを追加する
- [x] ViewModelのユースケース相当処理を移動する
- [x] `LogDateCalculator`とClockを今日画面でも使用する
- [x] AI接続未設定をユーザー向けError状態へ変換する
- [x] サマリー生成の重複状態更新を共通化する
- [x] ViewModelとUseCaseのUnit Testを追加する
- [x] Android unit testとlintを実行する
- [x] 関連Docsを更新する

## 受け入れ条件

- [x] 非同期状態で不正なBoolean組み合わせを作れない
- [x] ViewModelがTag Generation Repositoryを直接組み立てて呼ばない
- [x] チャット送信処理をUIなしでUnit Testできる
- [x] 朝4時区切りのlogDateを今日画面でも使う
- [x] AI接続未設定時にユーザー向けError状態が表示可能になる
- [x] 既存のチャット、タグ、サマリー生成結果が変わらない
- [x] Android unit testとlintが成功する
- [ ] ユーザが現行機能の挙動が変わっていないことを確認する

## 確認方法

1. UseCaseとViewModelのUnit Testを実行する
2. Idle、Loading、Success、Errorの各状態遷移を確認する
3. 3:59と4:00の今日画面logDateをテストする
4. API URL未設定時のチャット送信状態をテストする
5. 実機でチャット、単日タグ、一括タグ、日次・週次・月次サマリーを操作する

## 影響範囲

- UI: 状態モデルの受け取り方
- Android: Presentation、Domain UseCase、ViewModel Factory
- Backend: なし
- DB: schema変更なし
- AI: 呼び出し契約変更なし
- Docs: Architecture、Testing

## 未決事項

- なし

## 実装結果

- Presentation共通の`OperationState`を追加し、チャット・タグ・サマリーの非同期状態を統一した
- `SendChatMessageUseCase`がPrompt設定取得、ユーザー発言保存、AI応答取得・保存を担当する
- `GenerateTagsForLogDateUseCase`と`GenerateRecentMissingTagsUseCase`へタグ生成ルールを移した
- Today ViewModelへClockを注入し、`LogDateCalculator`による朝4時境界へ統一した
- AI未設定時は生ログ保存後に画面へError状態を公開する
- `:app:testDebugUnitTest :app:lintDebug`の成功を確認した
- 実機でのチャット、タグ、サマリー生成確認は未実施
