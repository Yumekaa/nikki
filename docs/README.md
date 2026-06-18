# Documentation Guide

## 目的

このディレクトリは、人生ログアプリ（仮）の仕様・設計・実装ルール・タスク分解を管理するためのドキュメント置き場です。

このプロジェクトでは、実装中に決まった仕様や判断理由をできるだけドキュメントに残します。後続のAIや人間が途中から参加しても、仕様・設計意図・次にやることを再発見しやすい状態を目指します。

---

## ドキュメント一覧

### 仕様

- `docs/spec/life_log_app_spec.md`
  - 要求仕様書
  - アプリで実現したい体験、MVP、将来機能を書く

- `docs/spec/life_log_app_technical_design.md`
  - 詳細設計メモ
  - データ保存、Room、バックエンド、AI処理、サマリー生成タイミングなどを書く

- `docs/spec/summary_generation_format.md`
  - サマリー生成フォーマット仕様
  - 日次・週次・月次サマリーでAIが生成するセクション、抽出ルール、出力形式を書く

### 設計・ルール

- `docs/domain.md`
  - ドメイン用語集
  - 実装で使う概念、名前、境界を定義する

- `docs/architecture.md`
  - アーキテクチャ方針
  - Android、Backend、DB、AI連携の責務分割を書く

- `docs/code-guidelines.md`
  - コード品質ルール
  - 命名、責務分割、共通化、エラーハンドリングなどを書く

- `docs/commit-guidelines.md`
  - コミットメッセージの形式、type、emojiの使い分けを書く

- `docs/ui-guidelines.md`
  - UI実装ルール
  - 画面構成、ナビゲーション、表示状態、チャットUI、サマリーUIなどを書く

- `docs/api-contract.md`
  - API契約
  - AndroidとBackendのリクエスト・レスポンス、エラー形式を書く

- `docs/deployment.md`
  - デプロイ設計
  - AWS CDKで作成されるリソース、bootstrap/deployの違い、課金・削除時の注意を書く

- `docs/testing.md`
  - テスト・検証方針
  - 重点的に確認すべき仕様、手動確認、ユニットテスト方針を書く

- `docs/development-workflow.md`
  - 開発作業プレイブック
  - 今回うまく回った作業サイクル、ユーザとのすり合わせ、検証、コミット単位を書く

### タスク管理

- `docs/issue-guidelines.md`
  - イシューの書き方
  - 1つのイシューに含める情報、粒度、完了条件を書く

- `docs/issues/README.md`
  - MVPまでのイシュー一覧
  - 上から実行していくとアプリが形になる順番で並べる

- `docs/worklog/README.md`
  - ロードマップ外の差し込み改善・調査・補助作業の記録を書く

---

## ドキュメント更新ルール

- 仕様判断が発生したら、該当するドキュメントに残す
- 実装だけを変更して、仕様ドキュメントを置き去りにしない
- 既存仕様と矛盾する変更をする場合は、先に仕様ドキュメントを更新する
- イシューは作業単位・実装ログであり、仕様の単一情報源として扱わない
- イシュー内で仕様判断が具体化した場合は、実装前または実装と同時に、該当する仕様・設計ドキュメントへ反映する
- 同じ内容を複数のドキュメントに重複して詳述しない
- 詳細が必要な場合は、該当する単一情報源のドキュメントに書き、他のドキュメントからは参照する
- 新しいタスクを始める前に、関連する仕様・設計・イシューを確認する
- イシュー完了時は、受け入れ条件を満たしたか確認する
- 実装中に新しい未決事項が出たら、該当ドキュメントに「未決事項」として残す
- イシュー完了後に、作業中に固まった仕様・設計判断を見直し、単一情報源側のドキュメントが最新になっているか確認する

---

## 作業タイプ別の参照先

毎回すべてのドキュメントを読む必要はありません。作業内容に応じて、必要なドキュメントだけを参照します。

### 仕様を確認・変更するとき

- 必須: `docs/spec/life_log_app_spec.md`
- 実装方式に関わる場合のみ: `docs/spec/life_log_app_technical_design.md`
- サマリー生成内容に関わる場合のみ: `docs/spec/summary_generation_format.md`
- 用語が増える場合のみ: `docs/domain.md`

### 設計判断を確認・変更するとき

- 必須: `docs/spec/life_log_app_technical_design.md`
- レイヤーや責務分割に関わる場合のみ: `docs/architecture.md`
- 用語の意味に関わる場合のみ: `docs/domain.md`

### イシューを作るとき

- 必須: `docs/issue-guidelines.md`
- MVP上の位置づけを確認する場合: `docs/issues/README.md`
- 対象機能の仕様が必要な場合のみ: 関連する仕様・設計ドキュメント

### 差し込み作業を記録するとき

- 必須: `docs/worklog/README.md`
- 関連するロードマップイシューがある場合のみ: `docs/issues/README.md`

### イシューを実装するとき

- 必須: 対象イシュー本文
- 必須: `docs/code-guidelines.md`
- UIを変更する場合のみ: `docs/ui-guidelines.md`
- APIを変更する場合のみ: `docs/api-contract.md`
- ドメインルールを変更する場合のみ: `docs/domain.md`
- レイヤー構成や配置に迷う場合のみ: `docs/architecture.md`
- テスト方針が必要な場合のみ: `docs/testing.md`

### UIを変更するとき

- 必須: `docs/ui-guidelines.md`
- UIが扱う用語の意味が必要な場合のみ: `docs/domain.md`
- 画面の責務や配置に迷う場合のみ: `docs/architecture.md`

### APIを変更するとき

- 必須: `docs/api-contract.md`
- APIが扱うドメイン用語が必要な場合のみ: `docs/domain.md`
- Backendの責務分割に迷う場合のみ: `docs/architecture.md`

### デプロイ構成を確認・変更するとき

- 必須: `docs/deployment.md`
- Backendの責務分割に関わる場合のみ: `docs/architecture.md`
- APIの公開パスやレスポンスに関わる場合のみ: `docs/api-contract.md`

### テストや確認方法を決めるとき

- 必須: `docs/testing.md`
- イシューの完了条件を書く場合のみ: `docs/issue-guidelines.md`

### ドキュメント整理をするとき

- 必須: `docs/README.md`
- 重複を見つけた場合は、単一情報源へ寄せて他のドキュメントから参照する

### 開発作法を振り返るとき

- 必須: `docs/development-workflow.md`
- AGENTS.mdへ昇格する必要がある短いルールだけを抽出する
- 他リポジトリにも持ち出したい場合のみ、Skill化やAgent化を検討する

### コミットするとき

- 必須: `docs/commit-guidelines.md`

---

## ドキュメントの責務

- 要求仕様書には「何を実現したいか」を書く
- 詳細設計メモには「どう実現するか」を書く
- ドメインには「言葉の意味」を書く
- アーキテクチャには「どこに何を書くか」を書く
- イシューには「今回どこまで実装するか」と「実行結果」を書く
- イシューには仕様の要約を書いてよいが、仕様そのものは単一情報源のドキュメントへ寄せる
- コードやUIの細かい判断は、ガイドラインに沿って行う

---

## イシューと仕様ドキュメントの関係

イシューは実装を進めるための作業チケットです。仕様書、詳細設計書、ドメイン定義、API契約、UIルール、テスト方針の代わりにはしません。

運用フロー:

1. イシュー作成時は、既存の単一情報源ドキュメントを参照し、必要な仕様を要約する
2. イシュー内で新しい仕様判断や設計判断が出た場合は、該当する単一情報源ドキュメントへ反映する
3. 実装時は、イシューだけでなく、作業タイプ別の参照先に従って必要な単一情報源ドキュメントを確認する
4. イシュー完了時は、実装結果と受け入れ条件の達成状況をイシューに残す
5. 必要に応じて、完了済みイシューの内容を材料として、要求仕様書・詳細設計書・各設計ドキュメントを更新する

このフローにより、イシューは作業履歴として残し、長期的に参照すべき仕様は単一情報源ドキュメントへ集約します。

---

## 単一情報源

- 用語定義: `docs/domain.md`
- 実装構造と責務分割: `docs/architecture.md`
- コミットメッセージ規約: `docs/commit-guidelines.md`
- UIルール: `docs/ui-guidelines.md`
- API契約: `docs/api-contract.md`
- デプロイ構成: `docs/deployment.md`
- テスト観点: `docs/testing.md`
- 開発作業プレイブック: `docs/development-workflow.md`
- MVP実装順: `docs/issues/README.md`
- ロードマップ外の作業履歴: `docs/worklog/README.md`
- AI人格の扱い: `docs/spec/life_log_app_technical_design.md`
