# 013 AndroidからBackendのAIチャットAPIを呼ぶ

## 目的

返信が必要なユーザ発言を保存したあと、AndroidアプリからBackendの `POST /ai/chat` を呼べるようにする。

## 背景

AI APIキーはAndroidアプリに持たせず、AndroidはBackend APIだけを呼ぶ。Backend URLが未設定の開発環境でも、ユーザ発言のRoom保存は壊さない必要がある。

## 関連ドキュメント

- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/issues/README.md`

## 対象範囲

- Androidに `POST /ai/chat` 用のRepository/Clientを追加する
- Backend API base URLをBuildConfigで受け取れるようにする
- 返信必要なMessage保存後に、保存済みログを文脈としてBackendへ送る
- Backend URL未設定時はAI呼び出しをスキップする
- 返信不要MessageではAI呼び出しを行わない
- Android unit testを追加する

## 対象外

- AI応答MessageのRoom保存
- AIエラーのUI表示やリトライ
- Backend URLのデプロイ値確定
- OpenAIなど外部AI APIの呼び出し

## 実装タスク

- [x] Android側のAIチャットRepositoryインターフェースを追加する
- [x] `POST /ai/chat` のHTTP client実装を追加する
- [x] Backend API base URLをBuildConfigへ追加する
- [x] MainActivityからTodayChatViewModelへAIチャットRepositoryを注入する
- [x] 返信必要な送信時だけBackend APIを呼ぶ
- [x] Unit Testを追加する
- [x] Android unit testを実行する
- [x] 受け入れ条件を確認し、ロードマップを更新する

## 受け入れ条件

- [x] `NIKKI_API_BASE_URL` が設定されている場合、返信必要なMessage送信後に `POST /ai/chat` が呼ばれる
- [x] API request bodyが `docs/api-contract.md` の `POST /ai/chat` に沿っている
- [x] API responseのassistant MessageをAndroid側の応答モデルへ変換できる
- [x] `NIKKI_API_BASE_URL` が未設定の場合、Room保存は成功し、AI呼び出しはスキップされる
- [x] 返信不要トグルONで送信したMessageではAI呼び出しが行われない
- [x] このイシューではassistant MessageをRoomへ保存しない

## 確認方法

- Android unit testを実行する
  - 実行済み: `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest`
  - 結果: 成功

## 影響範囲

- UI: なし
- Android: Remote client、Repository、ViewModel配線、Manifest、BuildConfig
- Backend: なし
- DB: なし
- AI: Backend API呼び出しの入口のみ
- Docs: イシューとロードマップ

## 未決事項

- 実際に使用するBackend API URLは、デプロイ後に `NIKKI_API_BASE_URL` または Gradle property `nikkiApiBaseUrl` で設定する。
