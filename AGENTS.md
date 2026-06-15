# AGENTS.md

## ドキュメント優先

- プロダクト上の判断、実装上の判断、タスク分解はできるだけドキュメントに残す。
- 作業前に `docs/README.md` の「作業タイプ別の参照先」を確認し、作業内容に必要なドキュメントだけを読む。
- 明確な理由なく `docs/` 配下を総なめしない。
- 実装中に新しい仕様判断が発生した場合は、チャットやコード内だけに残さず、関連ドキュメントを更新する。
- `docs/spec/life_log_app_spec.md` は要求仕様書として扱う。
- `docs/spec/life_log_app_technical_design.md` は詳細設計書として扱う。
- `docs/domain.md`、`docs/architecture.md`、`docs/ui-guidelines.md`、`docs/api-contract.md`、`docs/testing.md` を実装時の参照ドキュメントとして扱う。

## イシュー単位の作業

- 小さな修正を超える実装では、コードを書く前に作業をイシュー単位へ分解する。
- イシューの構成と受け入れ条件は `docs/issue-guidelines.md` に従う。
- MVPまでのロードマップとして `docs/issues/README.md` を使う。
- 各イシューは単独で実行できる粒度にし、対象範囲、対象外、受け入れ条件、確認方法を明確に書く。
- 実装内容がまだ曖昧で、実装可能な粒度まで計画やイシュー分解が完了していない場合は、コードを書かない。先に仕様、対象範囲、受け入れ条件、確認方法をドキュメント化し、ユーザと合意してから実装に進む。

## Git操作

- Codexはこのリポジトリで、作業内容の確認と作業単位のコミットに必要なGitコマンドを実行してよい。
- 許可対象は、`git status`、`git diff`、`git log`、`git show`、`git add`、`git commit` など、ローカルの確認とコミット作成に必要な操作に限る。
- 小さな修正を超える実装では、原則として1イシューまたは1作業単位ごとにコミットする。
- コミット前に `git status` と `git diff` を確認し、ユーザの未コミット変更や対象外の変更を同じコミットに混ぜない。
- コミットメッセージは `docs/commit-guidelines.md` に従い、GitmojiとConventional Commits風のtypeを組み合わせた短い日本語または英語にする。
- `git push`、`git pull`、`git fetch`、`git merge`、`git rebase`、`git branch`、`git switch`、`git checkout`、`git reset`、remote設定変更、タグ操作、履歴改変、force系操作は、ユーザが明示的に依頼した場合を除き実行しない。
- Codexのコマンド自動承認ルールは `.codex/rules/default.rules` に定義し、ローカルGitの確認・ステージ・コミットのみを許可する。
- 破壊的なGit操作やリモートに影響するGit操作が必要な場合は、実行前に目的、影響範囲、必要なコマンドを説明し、ユーザの承認を得る。
- コミット後は、コミットに含めた変更概要と、実行した確認を報告する。

## フォーマットとLint

- コードを書いたり変更したりした後は、プロジェクトにPrettierのコマンドまたは設定がある場合、Prettierでフォーマットする。
- コードを書いたり変更したりした後は、プロジェクトにESLintのコマンドまたは設定がある場合、ESLintチェックを実行する。
- 必要なスクリプトや設定がまだ定義されていない場合は、フォーマットやLintチェックを実行できなかったことと、不足しているものを報告する。
