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

- `docs/ui-guidelines.md`
  - UI実装ルール
  - 画面構成、ナビゲーション、表示状態、チャットUI、サマリーUIなどを書く

- `docs/api-contract.md`
  - API契約
  - AndroidとBackendのリクエスト・レスポンス、エラー形式を書く

- `docs/testing.md`
  - テスト・検証方針
  - 重点的に確認すべき仕様、手動確認、ユニットテスト方針を書く

### タスク管理

- `docs/issue-guidelines.md`
  - イシューの書き方
  - 1つのイシューに含める情報、粒度、完了条件を書く

- `docs/issues/README.md`
  - MVPまでのイシュー一覧
  - 上から実行していくとアプリが形になる順番で並べる

---

## ドキュメント更新ルール

- 仕様判断が発生したら、該当するドキュメントに残す
- 実装だけを変更して、仕様ドキュメントを置き去りにしない
- 既存仕様と矛盾する変更をする場合は、先に仕様ドキュメントを更新する
- 同じ内容を複数のドキュメントに重複して詳述しない
- 詳細が必要な場合は、該当する単一情報源のドキュメントに書き、他のドキュメントからは参照する
- 新しいタスクを始める前に、関連する仕様・設計・イシューを確認する
- イシュー完了時は、受け入れ条件を満たしたか確認する
- 実装中に新しい未決事項が出たら、該当ドキュメントに「未決事項」として残す

---

## 作業タイプ別の参照先

毎回すべてのドキュメントを読む必要はありません。作業内容に応じて、必要なドキュメントだけを参照します。

### 仕様を確認・変更するとき

- 必須: `docs/spec/life_log_app_spec.md`
- 実装方式に関わる場合のみ: `docs/spec/life_log_app_technical_design.md`
- 用語が増える場合のみ: `docs/domain.md`

### 設計判断を確認・変更するとき

- 必須: `docs/spec/life_log_app_technical_design.md`
- レイヤーや責務分割に関わる場合のみ: `docs/architecture.md`
- 用語の意味に関わる場合のみ: `docs/domain.md`

### イシューを作るとき

- 必須: `docs/issue-guidelines.md`
- MVP上の位置づけを確認する場合: `docs/issues/README.md`
- 対象機能の仕様が必要な場合のみ: 関連する仕様・設計ドキュメント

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

### テストや確認方法を決めるとき

- 必須: `docs/testing.md`
- イシューの完了条件を書く場合のみ: `docs/issue-guidelines.md`

### ドキュメント整理をするとき

- 必須: `docs/README.md`
- 重複を見つけた場合は、単一情報源へ寄せて他のドキュメントから参照する

---

## ドキュメントの責務

- 要求仕様書には「何を実現したいか」を書く
- 詳細設計メモには「どう実現するか」を書く
- ドメインには「言葉の意味」を書く
- アーキテクチャには「どこに何を書くか」を書く
- イシューには「今回どこまで実装するか」を書く
- コードやUIの細かい判断は、ガイドラインに沿って行う

---

## 単一情報源

- 用語定義: `docs/domain.md`
- 実装構造と責務分割: `docs/architecture.md`
- UIルール: `docs/ui-guidelines.md`
- API契約: `docs/api-contract.md`
- テスト観点: `docs/testing.md`
- MVP実装順: `docs/issues/README.md`
- AI人格の扱い: `docs/spec/life_log_app_technical_design.md`
