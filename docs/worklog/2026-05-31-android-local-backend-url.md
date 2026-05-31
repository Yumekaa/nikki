# Android Backend URLのローカル設定対応

## 背景

Backend API疎通確認後、`-PnikkiApiBaseUrl=...` を付けずに再ビルドすると `NIKKI_API_BASE_URL` が空になり、AIチャットAPI呼び出しがスキップされることが分かった。

継続開発では毎回Gradle propertyを指定する運用が煩雑なため、Android開発で一般的な `android/local.properties` に開発PCごとのBackend URLを置けるようにする。

## 実施内容

- `android/local.properties` の `nikkiApiBaseUrl` をGradle build時に読む
- Backend URLの優先順位を `-PnikkiApiBaseUrl`、`android/local.properties`、環境変数、空文字の順にする
- `docs/deployment.md` に設定方法と優先順位を追記する

## 関連するロードマップイシュー

- `013-connect-android-to-chat-api`

## 関連コミット

- この作業を含むコミット

## 確認方法

- `android/local.properties` に `nikkiApiBaseUrl` を設定する
- `-PnikkiApiBaseUrl` を付けずに `.\gradlew.bat assembleDebug` が成功することを確認する
- 実機またはエミュレータに `.\gradlew.bat installDebug` し、返信不要OFFの送信でBackend APIから応答が返ることを確認する
