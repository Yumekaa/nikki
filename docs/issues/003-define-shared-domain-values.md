# 003 共有ドメイン値の定数方針を決める

## 目的

Android、Backend、API契約で使うドメイン上の固定値を整理し、実装時に文字列や数値が散らばらないようにする。

このイシューでは、実際のAndroid/Backendコードにはまだ定数を実装しない。まず、どの値を共有ドメイン値として扱うか、どの名前で扱うか、どこを単一情報源にするかを決める。

## 背景

このアプリでは、MessageのRole、SummaryType、SyncStatus、日付切り替え時刻、タイムゾーンなど、複数の層で同じ意味を持つ値を扱う。

これらを各実装箇所に文字列直書きすると、Android、Backend、API契約、DB保存形式の間で不一致が起きやすい。実装前に共有値の方針を決めておく。

## 関連ドキュメント

- `docs/issues/README.md`
- `docs/issue-guidelines.md`
- `docs/domain.md`
- `docs/spec/life_log_app_technical_design.md`
- `docs/api-contract.md`
- `docs/architecture.md`
- `docs/code-guidelines.md`

## 対象範囲

- 共有ドメイン値として扱う項目を定義する
- 各項目の値候補を定義する
- AndroidとBackendで使う命名方針を決める
- API上の文字列表現を決める
- 日付切り替え時刻とタイムゾーンを固定値として定義する
- 実装時にどの層へ定数を置くかの方針を決める
- 決定内容を `docs/domain.md` または関連ドキュメントへ反映する

## 対象外

- Androidコードへの定数実装
- Backendコードへの定数実装
- Room Entityの作成
- API DTOの実装
- DBスキーマ作成
- 日付計算ロジックの実装
- リモートGit操作・履歴改変

## 実装タスク

- [x] Message Roleの値を確定する
- [x] Summary Typeの値を確定する
- [x] Sync Statusの値を確定する
- [x] Sourceの値を確定する
- [x] Metric Typeの値を確定する
- [x] 日付切り替え時刻を確定する
- [x] 標準タイムゾーンを確定する
- [x] PromptProfileの初期ID方針を決める
- [x] APIエラーコードの初期方針を決める
- [x] 決定内容を `docs/domain.md` に反映する
- [x] 必要に応じて `docs/api-contract.md` の表記を合わせる

## 受け入れ条件

- [x] Message Roleの値が明文化されている
- [x] Summary Typeの値が明文化されている
- [x] Sync Statusの値が明文化されている
- [x] Sourceの値が明文化されている
- [x] Metric Typeの値が明文化されている
- [x] 日付切り替え時刻が明文化されている
- [x] 標準タイムゾーンが明文化されている
- [x] PromptProfileの初期ID方針が明文化されている
- [x] APIエラーコードの初期方針が明文化されている
- [x] 実装時に参照すべき単一情報源が明確になっている
- [x] このイシューではAndroid/Backendコードが実装されていない

## 確認方法

以下をドキュメント上で確認する。

- `docs/domain.md` に共有ドメイン値がまとまっている
- `docs/api-contract.md` の文字列表現と `docs/domain.md` の値が矛盾していない
- 新しい実装者が、RoleやSummaryTypeなどの値を推測せず参照できる
- Android/Backendコードの実装に進む前に、定数化すべき値が把握できる

## 影響範囲

- UI: なし
- Android: 将来の定数実装方針に影響
- Backend: 将来の定数実装方針に影響
- DB: 将来の保存値に影響
- AI: PromptProfile ID、AI処理種別、APIエラー方針に影響
- Docs: `docs/domain.md`、必要に応じて `docs/api-contract.md`

## 未決事項

なし

## 確定事項

### 配置方針

- Android側のドメイン値は `app.lifelog.nikki.domain.model` に置く
- Android側のAPI/DB文字列との変換は `app.lifelog.nikki.data.mapper` に置く
- Backend側のドメイン値は `backend/src/domain` に置く
- Backend側のAPI DTOとの変換はDTOまたはmapperで扱う
- ドメイン値をUI層、API DTO、Room Entityに直接散らばらせない

### APIエラーコード方針

- HTTPステータスコードは標準の意味に従う
- アプリ独自のAPIエラーコードは、Android側が分岐に使う必要があるものだけ定義する
- 「たぶん必要」という理由だけで未実装機能のエラーコードを先に増やさない
- 初期は以下の4種のみ定義する
- DB、認証、同期などのエラーコードは、対象機能を実装する時点で追加する

### Message Role

- `user`
- `assistant`
- `system`

### Summary Type

- `daily`
- `weekly`
- `monthly`

### Sync Status

- `local_only`
- `pending`
- `synced`
- `failed`

### Source

- `android`

将来候補:

- `web`
- `slack`
- `discord`

### Metric Type

- `tag_count`
- `person_count`
- `emotion_count`
- `episode_score`

### 日付・時刻

- 標準タイムゾーン: `Asia/Tokyo`
- 日付切り替え時刻: `04:00`

### PromptProfile ID

- 初期チャット応答: `chat-friendly-default`
- タグ生成: `tag-default`
- サマリー生成: `summary-friendly-default`

### API Error Code

- `AI_TIMEOUT`
- `AI_PROVIDER_ERROR`
- `INVALID_REQUEST`
- `INTERNAL_ERROR`
