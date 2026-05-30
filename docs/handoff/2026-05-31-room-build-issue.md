# 2026-05-31 Room build issue handoff

## 目的

005「Roomスキーマを作成する」の実装後、Android Studio上でユニットテストを実行しようとしたところ、ビルド設定の問題でテスト実行前に止まっている。

このメモは、次の作業者が現在の状態と次に確認すべきことを復元できるように残す。仕様の単一情報源ではなく、作業引き継ぎ用のメモとして扱う。

## 現在の状態

- 005のRoom Entity / DAO / Database / TypeConverter / in-memory Room Unit Testは実装済み
- `docs/issues/005-create-room-schema.md` の受け入れ条件は完了済み
- Codex環境で `NikkiDatabaseTest` の実行に成功済み
- 現在のGit運用方針は `AGENTS.md` と `docs/issue-guidelines.md` に従う。作業単位のローカルコミットはCodexが実行してよい

## 解決状況

- AGP 9 built-in Kotlin と KSP の生成ソース登録の噛み合わせにより、`kotlin.sourceSets` 制約でGradle設定が止まっていた
- `android/gradle.properties` に `android.disallowKotlinSourceSets=false` を追加し、KSPの生成ソース登録を許可した
- Room schema jsonは `android/app/schemas` に出力された
- `NikkiDatabaseTest` は `.\gradlew.bat --no-daemon "-Dkotlin.compiler.execution.strategy=in-process" :app:testDebugUnitTest --tests app.lifelog.nikki.data.local.NikkiDatabaseTest` で成功した
- このメモは履歴として残し、現在の完了状況は `docs/issues/005-create-room-schema.md` を正とする

## ユーザが確認したエラー

Android Studio / Gradle側で以下のエラーが出ている。

```text
Using kotlin.sourceSets DSL to add Kotlin sources is not allowed with built-in Kotlin.
Kotlin source set 'debug' contains: [
  C:\Users\Yumeka\Documents\vscode_workspace\nikki\android\app\build\generated\ksp\debug\kotlin,
  C:\Users\Yumeka\Documents\vscode_workspace\nikki\android\app\build\generated\ksp\debug\java
]
Solution: Use android.sourceSets DSL instead.
For more information, see https://developer.android.com/r/tools/built-in-kotlin
To suppress this error, set android.disallowKotlinSourceSets=false in gradle.properties.
```

また、`NikkiDatabaseTest` 上で以下も表示されている。

```text
Unresolved reference 'RobolectricTestRunner'.
```

## 現時点の解釈

主原因はKotlinコードそのものではなく、AGP 9系の built-in Kotlin と KSP / Room の設定の噛み合わせと考えられる。

- Roomは `@Entity` / `@Dao` からDB操作用コードを生成する
- 現在は生成処理にKSPを使っている
- KSPの生成先が `android/app/build/generated/ksp/...` に作られる
- built-in Kotlinでは、生成コードを `kotlin.sourceSets` DSL経由で追加する方式が制限されている
- そのため、KSP生成物をソースとして扱う段階でGradleが止めている

`RobolectricTestRunner` の未解決は、Gradle build / syncが完了していないため、`testImplementation(libs.robolectric)` がIDEに正しく認識されていない二次的な問題の可能性が高い。

## 関連ファイル

- `docs/issues/005-create-room-schema.md`
- `android/gradle/libs.versions.toml`
- `android/build.gradle.kts`
- `android/app/build.gradle.kts`
- `android/gradle.properties`
- `android/app/src/test/java/app/lifelog/nikki/data/local/NikkiDatabaseTest.kt`
- `android/app/src/main/java/app/lifelog/nikki/data/local/NikkiDatabase.kt`
- `android/app/src/main/java/app/lifelog/nikki/data/local/entity/*`
- `android/app/src/main/java/app/lifelog/nikki/data/local/dao/*`
- `android/app/src/main/java/app/lifelog/nikki/data/local/converter/RoomTypeConverters.kt`

## 現在の依存関係設定

`android/gradle/libs.versions.toml` の主要値:

```toml
agp = "9.2.0"
kotlin = "2.2.10"
ksp = "2.2.10-2.0.2"
room = "2.8.4"
robolectric = "4.16.1"
```

`android/app/build.gradle.kts` では以下を使っている。

```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
    arg("room.incremental", "true")
}

dependencies {
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.runtime)
    ksp(libs.androidx.room.compiler)
    testImplementation(libs.androidx.room.testing)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.robolectric)
}
```

## 次にやること

1. AGP 9 built-in Kotlin と KSP / Room の公式推奨構成を確認する
2. `android/app/build.gradle.kts` のKSP / Room schema設定をAGP 9向けに修正する
3. 可能なら `android.disallowKotlinSourceSets=false` は最初の解決策にしない
4. ただし、KSP側の未対応が原因で公式にも回避策が必要な場合は、理由を明記したうえで `android/gradle.properties` へ追加する
5. Android StudioでGradle SyncまたはBuildが通ることを確認する
6. `NikkiDatabaseTest` をAndroid Studio上で実行する
7. 成功したら `docs/issues/005-create-room-schema.md` の `in-memory RoomのUnit Testが成功する` にチェックを入れる

## 判断方針

- まず公式ドキュメントに沿って直す
- エラー文に出ている `android.disallowKotlinSourceSets=false` は、制約を緩める回避策なので、採用する場合は理由を残す
- Room Entity / DAO / Database / Testの仕様変更は、今回のビルド問題を解くためには原則不要
- 依存関係のバージョンを変更する場合は、`android/gradle/libs.versions.toml` に集約する
- テスト成功前に005を完了扱いにしない

## 参照すべき公式情報

- built-in Kotlin: https://developer.android.com/build/migrate-to-built-in-kotlin
- AGP 9 release notes: https://developer.android.com/build/releases/agp-9-0-0-release-notes
- Room release notes / Room Gradle Plugin: https://developer.android.com/jetpack/androidx/releases/room

## このメモを読む人への注意

- Git運用方針は `AGENTS.md` と `docs/issue-guidelines.md` を正とする
- ドキュメントを読むときは `docs/README.md` の「作業タイプ別の参照先」に従い、`docs/` 配下を総なめしない
- イシューは作業ログであり、仕様の正本ではない
- 仕様判断が増えた場合は、イシューだけでなく該当する単一情報源ドキュメントへ反映する
