# Issues

## 目的

このディレクトリは、人生ログアプリ（仮）を実装可能なイシュー単位に分解して管理します。

原則として、ここに並んだ順番で実装するとMVPに近づく構成にします。

---

## MVPロードマップ

### Phase 0: ドキュメントとプロジェクト土台

- [x] `001-create-android-project.md`
  - Androidプロジェクトを作成する

- [x] `002-create-backend-project.md`
  - Lambda/CDKバックエンドの土台を作成する

- [x] `003-define-shared-domain-values.md`
  - Role、SummaryType、SyncStatus、日付切り替え時刻などの定数方針を決める

### Phase 1: ローカル保存

- [x] `004-implement-log-date-calculation.md`
  - 日本時間朝4時区切りの `logDate` 計算を実装する

- [x] `005-create-room-schema.md`
  - DailyThread、Message、Tag、SummaryなどのRoom Entity/DAOを作る

- [x] `006-create-message-repository.md`
  - Message保存・取得のRepositoryを作る

### Phase 2: チャット体験

- [x] `007-create-app-theme.md`
  - Material Designベースのテーマ、色、余白、タイポグラフィを整える

- [x] `008-create-today-chat-screen.md`
  - 今日のチャット画面を作る

- [x] `009-add-reply-not-required-toggle.md`
  - 入力欄横に返信不要トグルを追加する

- [x] `010-save-user-message-from-chat.md`
  - チャット入力をRoomに保存する

- [x] `011-create-date-history-screen.md`
  - 日付別履歴画面を作る

- [x] `030-refine-date-history-screen.md`
  - 履歴を日付一覧と日付詳細に分け、一覧にタグを表示する

- [x] `031-add-debug-demo-data-seed.md`
  - Debugビルドに表示確認用データを投入する

### Phase 3: Backend経由のAI応答

- [x] `012-implement-chat-api-contract.md`
  - `POST /ai/chat` のBackend APIを実装する

- [x] `013-connect-android-to-chat-api.md`
  - AndroidからBackendのAIチャットAPIを呼ぶ

- [x] `014-save-assistant-message.md`
  - AI応答をMessageとしてRoomに保存する

- [x] `015-handle-ai-errors.md`
  - AI応答失敗時もユーザの生ログを失わないようにする

### Phase 4: タグと日次サマリー

- [x] `016-implement-tag-generation-api.md`
  - `POST /ai/tags` を実装する

- [x] `017-save-generated-tags.md`
  - 生成タグをRoomに保存する

- [x] `018-implement-daily-summary-generation.md`
  - 朝4時以降に前日分の日次サマリーを生成できるようにする

- [x] `019-create-summary-list-screen.md`
  - サマリー一覧画面を作る

- [x] `020-create-summary-detail-screen.md`
  - サマリー詳細画面を作る

### Phase 5: 週次・月次サマリー

- [ ] `021-implement-weekly-summary-generation.md`
  - 週次サマリーを生成する

- [ ] `022-implement-monthly-summary-generation.md`
  - 月次サマリーを生成する

- [ ] `023-display-summary-metrics.md`
  - タグ集計、人物、感情傾向などのSummaryMetricを表示する

### Phase 6: 設定とプロンプト

- [ ] `024-create-settings-screen.md`
  - 設定画面を作る

- [ ] `025-create-prompt-profile-management.md`
  - PromptProfileを保存・選択できるようにする

- [ ] `026-apply-prompt-profile-to-ai-calls.md`
  - AI呼び出しでPromptProfileを使う

### Phase 7: 将来の同期準備

- [ ] `027-add-sync-status-fields.md`
  - 同期用フィールドを確認・整備する

- [ ] `028-design-sync-api.md`
  - `POST /sync/push` と `GET /sync/pull` を設計する

- [ ] `029-implement-initial-sync-push.md`
  - RoomからサーバーDBへデータを送る初期同期を実装する

---

## イシュー作成ルール

- 具体的なイシュー本文は `docs/issue-guidelines.md` のテンプレートに従う
- 実装前に対象イシューを作成する
- 実装中に仕様が変わったら、関連ドキュメントも更新する
- 完了後は受け入れ条件を確認する

---

## 確定事項

- Androidプロジェクト配置: `android/`
- Backendプロジェクト配置: `backend/`

## 未決事項

- Phaseごとのリリース単位
