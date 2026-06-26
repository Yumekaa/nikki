# 046 サマリーとチャットをMarkdown対応にする

## 目的

サマリーとチャットのAI出力を平文からMarkdownへ変え、箇条書き・引用・太字で読みやすく楽しく表示する。

## 背景

現在、サマリー詳細（`SummaryDetailContent` の `DetailSection`）もチャットのAI返答バブル（`ChatBubble`）も、すべて平文の `Text` で表示している。AIの出力も平文前提になっている。

このアプリはある程度の文量を読ませる性質があり、平文のままだと構造が見えず読みづらく、楽しさも乏しい。Markdownを有効にし、AIにもMarkdownで出力させることで、箇条書き・引用・太字が効いた表示にする。

設計方針はユーザーと合意済み。

- Markdownレンダリングをサマリーとチャットの両方に適用する
- AI出力もMarkdownで返す（サマリーはJSON構造を維持し、各テキストフィールド内をMarkdownにする）
- 採用ライブラリは `jeziellago/compose-markdown`（`MarkdownText`）で確定。Android専用・軽量で、定番の Markwon を Jetpack Compose 向けにラップしたもの。このプロジェクトはAndroid単体（KMPではない）なので、KMP向けレンダラは採用しない
- 使う記法は箇条書き・引用・太字・段落までに絞る。見出しや表以上の記法は使わない（実機のチャット振り返りでも、見出しが多いと大げさになるため）。記法の制御はプロンプト側で行う

なお `039-expand-ai-message-display-width.md` では「Markdownレンダリング」を対象外としていた。本イシューでチャット返答のMarkdown対応を回収する。

## サポートする記法

プロンプトでAIに使わせ、UIで描画する記法は以下に限定する。

- 箇条書き（`-` / `1.`）
- 引用（`>`）
- 強調（`**太字**`）
- 段落・改行

使わない記法（レンダラが対応していても、プロンプトで出力させない）。

- 見出し（`#`）。サマリーはUI側でセクションタイトルが付くため不要。チャットでも大げさになる
- 表、画像、リンク、コードブロック、タスクリスト、インラインHTML

## 関連ドキュメント

- `docs/ui-guidelines.md`
- `docs/api-contract.md`
- `docs/spec/summary_generation_format.md`
- `docs/code-guidelines.md`
- `docs/testing.md`
- `docs/issues/039-expand-ai-message-display-width.md`
- `docs/issues/045-rework-summary-content-for-discovery.md`

## 実装順

`045`（サマリー内容の作り直し）でセクション構成が固まってから本イシューを実装する。表示対象が変わるための手戻りを避ける。チャットのMarkdown対応は `045` と独立しているため、先行して着手してもよい。

## 対象範囲

### Android

- `jeziellago/compose-markdown` を導入する
  - `android/gradle/libs.versions.toml` に依存を追加する
  - JitPack経由のため、リポジトリ設定（`settings.gradle.kts` などの `maven { url = "https://jitpack.io" }`）を追加する
- サマリー詳細のセクション本文・AIコメントを `MarkdownText` で表示する
- チャットのAI返答バブル（assistant）を `MarkdownText` で表示する
- ユーザー発言バブルは平文の `Text` のままにする
- ダークテーマ・既存タイポグラフィと馴染む表示にする（文字色・リンク色などを既存テーマに合わせる）
- Android unit test を追加・更新する（レンダリング経路の最低限の確認）

### Backend

- サマリー生成プロンプトで、各テキストフィールド（セクション本文・AIコメント）をMarkdownで出力するよう指示する
  - JSONオブジェクトを返す構造は維持する
  - フィールド値の中身をMarkdownにする
- チャット応答プロンプトで、返答をMarkdownで出力してよいことを指示する
- 「箇条書き・引用・太字中心、見出しや表は使わない」というガイドをプロンプトへ入れる

### Docs

- `docs/ui-guidelines.md` にMarkdown表示の方針と、使う記法の範囲を追記する
- `docs/api-contract.md` のチャット・サマリーの記述に、テキストフィールドがMarkdown（箇条書き・引用・太字まで）を含む旨を追記する
- 必要に応じて `docs/spec/summary_generation_format.md` にMarkdown方針を追記する

## 対象外

- サマリー内容そのものの作り直し（body廃止・厳選）→ `045` で対応する
- ユーザー発言バブルのMarkdown表示
- 見出し・表・画像・数式・リンク・コードブロックなどの記法
- 任意HTMLのレンダリング
- KMP向けMarkdownレンダラの採用
- デプロイ実行

## 実装タスク

- [ ] `jeziellago/compose-markdown` の依存と JitPack リポジトリを追加する
- [ ] サマリー詳細のセクション本文・AIコメントを `MarkdownText` 表示にする
- [ ] チャットのAI返答バブルを `MarkdownText` 表示にする
- [ ] ダークテーマ・タイポグラフィと馴染むスタイルにする
- [ ] サマリー生成プロンプトにMarkdown出力指示（記法は箇条書き・引用・太字まで）を入れる
- [ ] チャット応答プロンプトにMarkdown出力指示を入れる
- [ ] 見出し・表以上の記法を使わせないガイドをプロンプトへ入れる
- [ ] Android unit test を追加・更新する
- [ ] Backend unit test を更新する
- [ ] 関連 Docs を更新する
- [ ] Prettier / ESLint を実行できる範囲で実行する

## 受け入れ条件

- [ ] サマリー詳細で、箇条書き・引用・太字がMarkdownとして描画される
- [ ] チャットのAI返答で、箇条書き・引用・太字が描画される
- [ ] ユーザー発言は平文のまま表示される
- [ ] AIがサマリー・チャットでMarkdown（箇条書き・引用・太字中心）を返す
- [ ] 見出しや表が出力・描画されない
- [ ] Markdownの生記号（`-`、`>`、`**` など）がそのまま見えていない
- [ ] ダークテーマで読みづらくならない
- [ ] Backend / Android unit test が成功する
- [ ] ユーザが実機で表示を確認し、承認する

## 確認方法

1. Backend / Android unit test を実行する
2. 実機でサマリーを生成し、箇条書き・引用・太字が描画されることを確認する
3. 実機でチャットのAI返答にMarkdownが描画されることを確認する
4. ユーザー発言が平文のままであることを確認する
5. 見出しや表が出ていないことを確認する
6. ダークテーマで読みやすさを確認する
7. ユーザが表示を確認・承認する

## 影響範囲

- UI: サマリー詳細（`SummaryListScreen`）、チャット（`TodayChatScreen` の `ChatBubble`）
- Android: `jeziellago/compose-markdown` 導入、依存関係（`libs.versions.toml`）、リポジトリ設定（JitPack）
- Backend: サマリー・チャットのプロンプト
- DB: なし
- AI: サマリー・チャットのプロンプト（Markdown出力）
- Docs: UIガイド、API契約、必要に応じてサマリー生成フォーマット仕様

## 未決事項

- なし（レンダラ・記法範囲・実装順は確定済み）
