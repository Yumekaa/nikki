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

- [x] `021-implement-weekly-summary-generation.md`
  - 週次サマリーを生成する

- [x] `022-implement-monthly-summary-generation.md`
  - 月次サマリーを生成する

- [x] `023-display-summary-metrics.md`
  - タグ集計、人物、感情傾向などのSummaryMetricを表示する

### Phase 6: OpenAI接続、設定、プロンプト

- [x] `024-connect-openai-provider-to-backend.md`
  - `POST /ai/chat` をOpenAI APIへ接続する

- [x] `025-create-settings-screen.md`
  - 設定画面を作る

- [x] `026-create-prompt-profile-management.md`
  - PromptProfileを保存・選択できるようにする

- [x] `027-apply-prompt-profile-to-ai-calls.md`
  - AI呼び出しでPromptProfileを使う

### Phase 7: タグ・サマリー生成体験

- [x] `028-connect-tag-provider-to-backend.md`
  - `POST /ai/tags` をOpenAI APIへ接続する

- [x] `029-generate-tags-from-history-screen.md`
  - 履歴画面から日付別にタグを生成・確認できるようにする

- [x] `030-generate-daily-summaries-from-summary-screen.md`
  - サマリー画面から未生成の日次サマリーをまとめて生成できるようにする

- [x] `031-generate-missing-tags-before-summary.md`
  - サマリー生成前に対象日の未生成タグも生成する

### Phase 8: チャット文脈強化

- [x] `032-add-past-context-to-chat-response.md`
  - チャット応答で、当日の全Messageに加えて直近サマリーと頻出タグを参照する

### Phase 9: AIタグ・AIサマリーの本実装

- [x] `033-improve-tag-generation-quality-and-logging.md`
  - タグ生成品質とログを改善する

- [x] `034-extend-summary-db-for-ai-sections.md`
  - AIサマリー用DBを拡張する

- [x] `035-implement-ai-summary-generation-api.md`
  - AIサマリー生成APIを実装する

- [x] `036-connect-android-summary-generation-to-ai.md`
  - Androidのサマリー生成をAIへ差し替える

### Phase 10: チャット体験改善

- [x] `037-fix-chat-message-ordering.md`
  - AI返答がユーザーメッセージの上に表示されることがある順序バグを修正する

- [x] `038-add-chat-loading-indicator.md`
  - AI返答待ち中にローディングバブルを表示する

- [x] `039-expand-ai-message-display-width.md`
  - AI返答バブルを画面全幅に広げて読みやすくする

### Phase 11: タグ集計の作り直し

- [x] `043-rework-tag-generation-for-aggregation.md`
  - タグ生成を集計向けトピックタグへ作り直す（Backend＋Docs、Few-shot含む）

- [x] `044-expand-existing-tag-candidates-for-aggregation.md`
  - タグ生成時の既存タグ供給を集計向けに広げる（Android）

### Phase 12: サマリー内容の作り直しとMarkdown表示

- [x] `045-rework-summary-content-for-discovery.md`
  - サマリーの本文要約を廃止し、発見・変化・パターン中心へ作り直す（Backend＋Docs＋Android表示）

- [x] `046-markdown-rendering-for-summary-and-chat.md`
  - サマリーとチャットのAI出力をMarkdown対応にする（Android UI＋Backendプロンプト）

- [x] `047-aggregate-tag-counts-for-summary-metrics.md`
  - タグ出現回数を確定集計し、週次・月次サマリーの集計に出す（Android）

### Phase 13: RPG UI刷新

- [ ] `048-define-rpg-ui-redesign.md`
  - RPG風UIモックを全画面・全状態へ適用できる仕様にする

- [x] `049-audit-android-ui-structure.md`
  - UI刷新前にAndroid UI構造を監査し、振る舞い不変のリファクタ範囲を確定する

- [ ] `050-extract-android-app-composition-root.md`
  - Composition RootとNavigation境界を分離し、Fake依存で起動できるようにする

- [ ] `051-stabilize-presentation-state-and-usecases.md`
  - 非同期状態を型安全にし、ViewModel内のUseCase相当処理を分離する

- [ ] `052-split-compose-feature-structure.md`
  - Compose画面をRoute、Screen、一覧、詳細、機能部品へ分割する

- [ ] `053-build-deterministic-ui-test-harness.md`
  - 実時刻・実通信に依存しない決定的なAndroid UIテスト基盤を作る

RPGデザイン基盤と画面刷新イシューは、048と049の承認後に追加する。

### Phase 14: 将来の同期準備

優先度は最低。実運用上の改善（チャット体験、タグ、サマリー）を優先する。

- [ ] `040-add-sync-status-fields.md`
  - 同期用フィールドを確認・整備する

- [ ] `041-design-sync-api.md`
  - `POST /sync/push` と `GET /sync/pull` を設計する

- [ ] `042-implement-initial-sync-push.md`
  - RoomからサーバーDBへデータを送る初期同期を実装する

---

## イシュー作成ルール

- 具体的なイシュー本文は `docs/issue-guidelines.md` のテンプレートに従う
- 実装前に対象イシューを作成する
- 実装中に仕様が変わったら、関連ドキュメントも更新する
- 完了後は受け入れ条件を確認する
- ロードマップにない差し込み改善・調査・補助作業は、この一覧に番号付きイシューとして追加しない
- 差し込み作業は `docs/worklog/` に記録し、必要なら元になったロードマップイシューやコミットを参照する

---

## 確定事項

- Androidプロジェクト配置: `android/`
- Backendプロジェクト配置: `backend/`

## 未決事項

- Phaseごとのリリース単位

## 将来候補

- 長期Memoryとユーザープロフィール
  - AIがユーザーの継続的な傾向、よく出るテーマ、好み、苦手な状況などを圧縮して保存する
  - ユーザー自身が、AIに記憶された自分のプロフィールを後から見られるようにする
  - チャット応答やサマリー生成で参照し、毎回初対面のような応答になることを避ける
  - MVPでは実装しない。保存形式、更新タイミング、編集/削除UI、プライバシー方針を別イシューで設計する
