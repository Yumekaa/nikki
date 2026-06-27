# Android UI構造監査

## 目的

RPG UI刷新前のAndroid UI構造を監査し、見た目の変更と構造変更を分離して進めるための判断材料を残す。

関連イシュー:

- `docs/issues/049-audit-android-ui-structure.md`

## 総評

現在のAndroidコードは、UI、Presentation、Domain、Dataの依存方向が概ね守られている。RoomやHTTP処理がComposableへ直接入り込んでおらず、全面的に作り直す必要はない。

一方で、主要機能を短期間で積み上げた結果、次の領域へ責務が集中している。

- `MainActivity`: DB、Repository、UseCase、ViewModel Factory、画面切り替え
- 各Screenファイル: Route、一覧、詳細、状態表示、ダイアログ、Preview
- `DateHistoryViewModel`: 履歴表示、タグ生成、一括生成、日付判定、表示変換
- `SummaryListViewModel`: 一覧表示、詳細読み込み、3種類の生成処理、表示変換

最大の課題はファイルの長さそのものではなく、実依存が`MainActivity`に固定されており、アプリ全体をFake依存で起動できないことである。安定したUIテストを作るには、まず依存の組み立てとUIの入口を分ける必要がある。

## 現状の規模

| 対象 | 行数 | 主な責務 |
| --- | ---: | --- |
| `SummaryListScreen.kt` | 567 | Route、一覧、詳細、生成メニュー、状態表示、Preview |
| `DateHistoryScreen.kt` | 485 | Route、一覧、詳細、タグ操作、状態表示、Preview |
| `DateHistoryViewModel.kt` | 407 | 履歴構築、タグ生成、一括生成、日付判定、表示変換 |
| `TodayChatScreen.kt` | 406 | Route、一覧、入力、吹き出し、自動スクロール、Preview |
| `SummaryListViewModel.kt` | 301 | 一覧、詳細、3種類の生成、表示変換 |
| `SettingsScreen.kt` | 279 | Route、設定一覧、編集、保存、Preview |
| `MainActivity.kt` | 約280 | Composition Root、ViewModel生成、画面切り替え |

行数は改善の根拠ではなく、変更理由の異なる責務が同じファイルにあることを分割判断の根拠とする。

## 依存関係

現在の主要な流れ:

```text
MainActivity
  -> Room / Remote Repositoryを生成
  -> UseCaseを生成
  -> ViewModel Factoryを生成
  -> 4つのViewModelを生成
  -> NikkiAppで選択中画面を切り替える

Screen
  -> ViewModelのStateFlowをcollect
  -> Content Composableへ値とイベントを渡す

ViewModel
  -> Repository / UseCaseを呼ぶ
  -> Domain ModelをUI Modelへ変換
  -> UiStateを更新する
```

UIからRoomやHTTPへの直接依存はなく、基本レイヤーは維持されている。

## 重要な監査結果

### 1. アプリ全体のテスト用差し替え口がない

`MainActivity`がDB、Repository、UseCase、ViewModel Factoryを直接生成している。

影響:

- Fake Repositoryでアプリ全体を起動できない
- UIテストが実DBや実設定へ引きずられやすい
- 本番Composition Rootと画面構成の責務が同居する
- 依存が増えるたびに`MainActivity`が肥大化する

推奨:

- 外部依存を所有する`NikkiAppContainer`を追加する
- `MainActivity`はContainerの取得、Debug seed、`setContent`だけにする
- `NikkiApp`とNavigationをActivityから分離する
- テストではFake Containerまたは各Stateless Screenを直接使えるようにする
- DIフレームワークは追加せず、小さい手動DIを維持する

### 2. 非同期処理のUI状態が不正な組み合わせを表現できる

タグ・サマリー生成状態は、以下の独立した値で表現されている。

```text
isGenerating: Boolean
isError: Boolean
message: String?
```

この形式では、生成中かつエラー、エラーだがメッセージなし、成功だが以前のエラーが残る、といった不正状態を型で禁止できない。

推奨:

```text
Idle
Loading(message)
Success(message)
Error(message)
```

のようなsealedな状態へ統一する。チャット、タグ、サマリーで表示は異なっても、状態の意味は揃える。

### 3. ViewModelへユースケース相当の処理が入り込んでいる

`DateHistoryViewModel`は次を担当している。

- 直近の生成対象日判定
- 既存タグ候補の期間と件数
- API呼び出し
- 生成結果の保存
- 5日分の逐次処理

`TodayChatViewModel`は次を担当している。

- Message生成
- Message保存
- Prompt設定の読み込み
- Chat Context構築
- AI API呼び出し
- Assistant Message保存

これらはUI状態管理よりもユースケースに近い。ViewModel単体テストを難しくし、同じ操作を別UIから再利用しにくくしている。

推奨:

- チャット送信とAI応答保存をUseCaseへ移す
- 単日タグ生成と直近未生成タグ一括生成をUseCaseへ移す
- ViewModelは入力、処理開始、結果に応じたUiState更新へ集中する

### 4. 画面内遷移とAndroidの戻る操作が統合されていない

現在はBottom Navigationを`rememberSaveable`で切り替え、履歴・サマリーの詳細選択は各ViewModelが保持している。Navigation back stackは存在せず、システムBackとの対応も明示されていない。

推奨:

- 4タブ程度のため、直ちにNavigation Composeを追加しない
- `NikkiAppState`へ選択中タブと戻る判断を集約する
- 詳細表示中は一覧へ戻し、それ以外は適切なタブまたはActivity終了へ委譲する
- ナビゲーション状態を純粋な状態遷移としてテストする

### 5. ScreenのRouteと表示本体は分かれているが、ファイル境界が大きい

各画面はViewModelを受け取るRoute相当のComposableと、値・イベントを受け取るContent Composableに分かれている。この方向は良い。

一方、一覧、詳細、状態表示、メニュー、Previewが単一ファイルに集まっている。RPG UI実装時に同じファイルへさらに部品を足すと、変更理由が増える。

推奨:

- `FeatureRoute`: ViewModel接続だけ
- `FeatureScreen`: Statelessな画面組み立て
- `FeatureList` / `FeatureDetail`: 画面固有の大きな表示単位
- `components`: 同じ機能内で再利用する部品
- `preview`: Preview用データ

へ分ける。ただし、数行のComposableを機械的に1ファイルずつ分割しない。

### 6. 見た目が似た部品に挙動差がある

チャット画面と履歴詳細には別々のメッセージバブルがある。

- チャットのAI応答はMarkdown表示
- 履歴のAI応答は平文表示
- AIバブルの最大幅が画面ごとに異なる
- 角丸、余白、色の定義が重複する

推奨:

- 会話メッセージ表示を、役割と表示場所を入力にする意味のある共通部品へ寄せる
- ユーザー発言は平文、AI応答はMarkdownという仕様を単一箇所にする
- RPG UIでは`NikkiMessageBubble`としてデザインシステム側へ置く

### 7. 表示値とデザイントークンが画面へ散在している

色はThemeに集約されている一方、余白、角丸、幅、アイコンサイズ、表示ラベル、日付形式は各画面に直書きされている。

確認できた例:

- 同じ日付Formatterが複数画面に存在する
- `RoundedCornerShape(8.dp)`が各画面に存在する
- 画面余白、カード余白、状態表示サイズが個別定義
- UI文字列の大半がKotlinコード内にある

推奨:

- RPG UI実装時にColor、Typography、Spacing、Border、Shadow、Icon Sizeをトークン化する
- 日付表示はUI Formatterへ集約する
- 操作文言とアクセシビリティ文言はAndroid string resourceを単一情報源にする
- 画面固有の数値まで無理に共通化しない

### 8. ライフサイクルを考慮したStateFlow購読になっていない

各Routeは`collectAsState()`を使っている。現在の構成では選択画面だけがCompositionへ入るため重大な問題は起きにくいが、Android UIでは`collectAsStateWithLifecycle()`を使う方が意図が明確である。

推奨:

- Lifecycle Compose依存を確認し、Routeで`collectAsStateWithLifecycle()`へ統一する

### 9. UIテストの実体がない

Compose UI Test依存は存在するが、`androidTest`には生成時のサンプルテストしかない。

不足しているもの:

- 主要画面の操作テスト
- ナビゲーションテスト
- 生成中・成功・失敗状態の表示テスト
- 安定したSemantics / testTag
- Fake依存でアプリを起動するテスト入口

推奨:

- テキストだけに依存せず、意味のあるSemanticsを定義する
- `testTag`は安定した主要操作・画面識別子だけに使う
- ネットワークを含むテストと、Fakeを使う決定的なUIテストを分ける
- アニメーションはテストクロックで制御できるようにする
- 実AWS/OpenAIを通る確認はE2Eではなく手動Smoke Testとして分離する

### 10. 詳細読み込み状態がUI上で区別できない

サマリー詳細は、選択後にmetricsとsectionsを非同期取得する。取得前は空データとして表示されるため、「本当に空」と「読み込み中」を区別できない。取得失敗状態もない。

履歴詳細も、表示構築とタグ取得の待機状態を持たない。

推奨:

- 一覧データと詳細データの状態を分離する
- 詳細は`Loading / Content / Error`を明示する
- 前の詳細データを次の選択へ表示しない

## 発見した機能上のリスク

監査中に、UI構造とは別に以下のリスクを確認した。リファクタへ紛れ込ませず、テストで再現してから修正する。

### 今日の日付が朝4時区切りを使っていない

`TodayChatViewModel`は`LocalDate.now(Asia/Tokyo)`を使っている。既存ドメイン仕様は朝4時区切りなので、0:00から3:59に不一致が起こる可能性がある。また、ViewModel生成後の日付切り替えも追従しない。

### 自動スクロールの対象indexが表示件数に依存している

`TodayChatContent`は`messages.size + 2`へアニメーションする。AIローディング有無によってLazyColumnの実際の最終indexが変わるため、存在しないindexを指定する可能性がある。

### AI接続未設定時の画面状態が不足する

AI Repositoryがnullの場合はログへ出力して終了するが、ユーザー向けエラー状態を設定しない。ユーザー発言は保存されるものの、返答待ちが起きなかった理由を画面から判断できない。

### 履歴詳細のAI応答がMarkdown表示されない

今日画面ではAI応答に`NikkiMarkdownText`を使うが、履歴詳細では通常の`Text`を使う。保存済みMarkdown記号がそのまま表示される可能性がある。

## Material3と自前UIの境界

WebのMUIとAndroidのMaterial3は同じ性質のものではない。Material3をすべて排除してボタン、入力、Switch、フォーカス、IME、Semanticsまで自作すると、アクセシビリティとOS連携の不具合を増やす可能性がある。

本プロジェクトでは次の境界を推奨する。

### 自分たちで所有する

- Color、Typography、Spacing、Border、Shadow
- コマンドウィンドウ
- ボタンの外観
- タグ、見出し、状態表示
- ナビゲーションの外観
- メッセージバブル
- ドット絵アニメーション
- Loading / Success / Errorの見せ方

### Compose / Materialの安定した基盤を利用する

- Text、画像描画、Layout、Lazy List
- Text Input、IME、Focus
- Click / Scroll / Semantics
- Window Insets
- 必要に応じてSwitchなど複雑な操作部品の挙動

外部UIライブラリは追加せず、Compose Foundationと必要最小限のMaterial3を土台に、Nikki固有のUIプリミティブを作る。

## テスト戦略

### 1. 純粋な状態遷移

- Destination切り替え
- Back操作
- 非同期処理の`Idle / Loading / Success / Error`
- 表示モデル変換
- 日付・ラベル・アイコン選択

これらはAndroid UIを起動せずUnit Testする。

### 2. Stateless Composable

- 入力値とイベントを直接渡して表示を確認する
- Fake Repositoryやネットワークを必要としない
- 主要操作には安定したSemanticsを付ける

### 3. アプリ統合UIテスト

- Fake Containerで固定データを供給する
- 今日、きろく、まとめ、せっていの移動
- 入力、返信不要、履歴詳細、サマリー詳細
- Loading、Success、Error状態

待ち時間、実時刻、実ネットワークへ依存させない。

### 4. 視覚確認

- 固定Previewデータを各画面で共有する
- スクリーンショット比較を導入する場合は、固定端末・固定フォント・固定アニメーション時刻を前提にする
- 実機確認は画面サイズ、キーボード、長文、システムバーを中心にする

### 5. 外部サービスSmoke Test

- API Gateway、Lambda、OpenAIを通る確認はUI回帰テストから分離する
- 成否とログを確認する少数の手動テストに限定する

## 実施タイミング

### RPG UI刷新前に行う

1. Composition Rootとアプリ入口を分離する
2. 画面遷移とBack操作を明示的な状態へする
3. ViewModelの非同期状態をsealedな状態へ整理する
4. ViewModel内のチャット・タグ生成処理をUseCaseへ移す
5. Route / Screen / 大きな画面単位を分割する
6. Fake依存で起動できるUIテスト基盤を作る
7. 発見した機能上のリスクを再現テスト付きで修正する

### RPG UI刷新と同時に行う

1. RPGデザイントークンを導入する
2. Nikki固有のUIプリミティブを作る
3. UI文字列とアクセシビリティ文言をresourceへ寄せる
4. 各画面のSemanticsを確定する
5. Previewデータを共通化する
6. Loading、Success、Error、EmptyをRPG表現へ置き換える

### 今回は行わない

- Backend、API、Roomの再設計
- 既存Repositoryの全面的な書き換え
- Hilt、KoinなどのDIフレームワーク導入
- Navigation Composeの即時導入
- Material3の全面排除
- Android依存バージョンの一括更新
- ライトテーマ実装

## Baseline確認

2026-06-27時点:

- `:app:testDebugUnitTest`: 67 tests、失敗0
- `:app:lintDebug`: error 0、warning 17
- UI/Navigation/ViewModelの実質的な自動テストは、Settings UiState以外ほぼ存在しない

LintのUI関連指摘:

- `TodayChatContent`のModifier引数順

その他:

- 未使用の初期テンプレート色resourceが残っている
- 依存更新警告はあるが、UI刷新と同時に一括更新しない

## 推奨する後続順

1. `050`: Composition RootとNavigation境界
2. `051`: Presentation状態とUseCase境界
3. `052`: Compose画面構造の分割
4. `053`: 決定的なUIテスト基盤
5. RPGデザインシステム
6. 画面単位のUI刷新

構造変更は、1意図1コミットで現行表示と挙動を維持しながら進める。
