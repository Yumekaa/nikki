# 050 AndroidのComposition RootとNavigation境界を分離する

## 目的

`MainActivity`から依存生成、アプリ画面構成、ナビゲーション状態を分離し、本番依存とFake依存のどちらでもアプリUIを起動できる構造にする。

## 背景

`MainActivity`はDB、Repository、UseCase、ViewModel Factory、Bottom Navigation、画面切り替えを担当している。この構造ではアプリ全体をFake依存で起動できず、決定的なUIテストを作りにくい。

4タブと一覧・詳細程度の構成なので、新しいDIフレームワークやNavigationライブラリは導入せず、小さい手動DIと明示的なApp Stateで整理する。

## 関連ドキュメント

- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/worklog/2026-06-27-android-ui-structure-audit.md`

## 対象範囲

- DB、Repository、UseCaseなど外部依存を所有する`NikkiAppContainer`を追加する
- `MainActivity`をActivity固有処理と`setContent`へ縮小する
- `NikkiApp`、Destination定義、Bottom NavigationをActivityから分離する
- 選択中タブとBack操作を扱う`NikkiAppState`を追加する
- Fake依存またはStateless Screenでテストできる入口を用意する
- 現行の4タブと一覧・詳細の挙動を維持する

## 対象外

- Hilt、KoinなどのDIフレームワーク
- Navigation Composeの導入
- RPGデザインの適用
- ViewModel内部ロジックの整理
- Backend、API、Room schemaの変更
- デプロイ

## 実装タスク

- [x] `MainActivity`の依存生成を`NikkiAppContainer`へ移す
- [x] `NikkiApp`とDestination定義を専用ファイルへ移す
- [x] 選択中タブとBack操作を`NikkiAppState`へ集約する
- [x] 詳細表示中のBack操作を一覧へ戻す
- [x] 4タブの選択状態を保存・復元できるようにする
- [x] Fake依存でUIを起動できる入口を作る
- [x] Navigation状態遷移のUnit Testを追加する
- [x] Android unit testとlintを実行する
- [x] 関連Docsを更新する

## 受け入れ条件

- [x] `MainActivity`がRepositoryやUseCaseの個別生成詳細を持たない
- [x] `NikkiApp`をActivityなしでComposeできる
- [x] 今日、きろく、まとめ、せっていを切り替えられる
- [x] 履歴・サマリー詳細でBackを押すと一覧へ戻る
- [x] Fake依存を使ったテスト入口がある
- [x] 新しいDI・Navigationライブラリを追加していない
- [x] Android unit testとlintが成功する
- [ ] ユーザが現行画面の挙動が変わっていないことを確認する

## 確認方法

1. Android unit testとlintを実行する
2. App Stateのタブ切り替えとBack操作をUnit Testする
3. 実機またはエミュレーターで4タブを切り替える
4. 履歴・サマリー詳細を開き、Android Backで一覧へ戻る
5. アプリ再生成後も選択中タブが復元されることを確認する

## 影響範囲

- UI: アプリ外枠、Bottom Navigation、Back操作
- Android: `MainActivity`、Composition Root、ViewModel生成
- Backend: なし
- DB: schema変更なし
- AI: なし
- Docs: Architecture、Testing

## 未決事項

- なし

## 実装結果

- `DefaultNikkiAppContainer`をActivity所有とし、本番依存の生成を集約した
- `NikkiAppContainer`が4画面のViewModel Factoryを公開し、Fake Containerへ差し替えられる境界を作った
- 詳細選択状態は各ViewModelを単一情報源として維持し、`NikkiAppState`はタブ選択とBack操作の判定だけを担当する
- `NikkiAppState`を`rememberSaveable`で保持し、選択中タブを保存・復元できるようにした
- `:app:testDebugUnitTest :app:lintDebug`の成功を確認した
- 実機またはエミュレーターでの手動確認は未実施
