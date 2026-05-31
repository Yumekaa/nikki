# Deployment

## 目的

このドキュメントは、AWS CDKでバックエンドをデプロイするときに作成されるAWSリソースと、運用上の注意点を定義します。

AndroidとBackendの責務分割は `docs/architecture.md`、API仕様は `docs/api-contract.md` を参照します。

---

## 現在の前提

- CDK app: `backend/src/app.ts`
- CDK stack: `NikkiBackendStack`
- Stack定義: `backend/src/stacks/nikki-backend-stack.ts`
- デプロイ先アカウントとリージョンは、実行時のAWS CLI認証情報とリージョン設定に従う
- 個人開発の初期検証では、リージョンは `ap-northeast-1` を想定する

---

## 現在のAWS構成図

```mermaid
flowchart LR
  subgraph Local["Local PC"]
    Android["Android App"]
    AwsCli["AWS CLI / CDK"]
  end

  subgraph Aws["AWS Account / ap-northeast-1"]
    subgraph Bootstrap["CDK bootstrap resources"]
      CdkBucket["S3 bucket<br/>CDK assets"]
      CdkRoles["IAM roles / policies<br/>CDK deploy"]
    end

    subgraph Stack["CloudFormation stack<br/>NikkiBackendStack"]
      Api["API Gateway REST API"]

      HealthLambda["Lambda<br/>HealthFunction"]
      ChatLambda["Lambda<br/>ChatFunction"]
      TagsLambda["Lambda<br/>TagsFunction"]

      Table["DynamoDB table<br/>NikkiLifeLog"]
      Logs["CloudWatch Logs"]
      LambdaRoles["IAM roles / policies<br/>Lambda execution"]
    end
  end

  Android -->|"GET /health"| Api
  Android -->|"POST /ai/chat"| Api
  Android -->|"POST /ai/tags"| Api

  Api --> HealthLambda
  Api --> ChatLambda
  Api --> TagsLambda

  HealthLambda --> Logs
  ChatLambda --> Logs
  TagsLambda --> Logs

  ChatLambda -. "current: not used" .-> Table
  TagsLambda -. "current: not used" .-> Table

  AwsCli -->|"pnpm cdk bootstrap"| Bootstrap
  AwsCli -->|"pnpm cdk deploy"| Stack
```

現時点では、AndroidアプリはAPI Gatewayを経由してLambdaを呼び出します。DynamoDBテーブルは作成されますが、現在のLambda handlerからはまだ読み書きしません。

---

## `pnpm cdk bootstrap` で作成されるもの

`pnpm cdk bootstrap` は、CDKが後続のデプロイで使うための土台をAWSアカウント内に作ります。

代表的には、次のようなリソースを含む `CDKToolkit` CloudFormation stack が作成されます。

- CDK assetを置くためのS3 bucket
- CDK deploy用のIAM role / policy
- CDK asset publish用のIAM role / policy
- CDKのバージョン管理用パラメータ

このコマンドはアプリ本体のAPIやLambdaを作るものではありません。CDKでデプロイするための準備です。

---

## `pnpm cdk deploy` で作成されるもの

`pnpm cdk deploy` は、`NikkiBackendStack` をCloudFormation stackとして作成または更新します。

現在のstackでは、以下のAWSリソースを作成します。

### API Gateway REST API

Androidアプリから呼び出すHTTP APIの入口です。

現在公開するパス:

- `GET /health`
- `POST /ai/chat`
- `POST /ai/tags`

現在は認証なしの初期構成です。URLを知っていれば呼び出せるため、公開範囲、認証、レート制限は今後の設計課題です。

### Lambda Functions

API Gatewayから呼び出されるNode.js 22のLambda関数です。

- `HealthFunction`
  - handler: `backend/src/handlers/health.ts`
  - timeout: 5秒
  - `GET /health` に対応
- `ChatFunction`
  - handler: `backend/src/handlers/chat.ts`
  - timeout: 15秒
  - `POST /ai/chat` に対応
  - OpenAI APIキーをSSM Parameter Storeから読み、OpenAI APIを呼び出す
- `TagsFunction`
  - handler: `backend/src/handlers/tags.ts`
  - timeout: 15秒
  - `POST /ai/tags` に対応

現在の `TagsFunction` はAPI契約確認用の仮実装です。`ChatFunction` はOpenAI APIを呼び出します。

### DynamoDB Table

将来の同期やサーバー側保存に使うためのDynamoDBテーブルです。

- tableName: `NikkiLifeLog`
- partition key: `pk` string
- sort key: `sk` string
- billingMode: `PAY_PER_REQUEST`
- removalPolicy: `RETAIN`

`RETAIN` のため、stackを削除してもテーブルは自動削除されません。データ消失を避ける設定ですが、検証後に完全削除したい場合はDynamoDB側で別途確認が必要です。

### IAM Role / Policy

CDKはLambda実行に必要なIAM roleやpolicyを自動作成します。

`ChatFunction` には、OpenAI APIキーを読むために `/nikki/dev/openai/api-key` への `ssm:GetParameter` と、SSM `SecureString` 復号用の `kms:Decrypt` 権限を付与します。

現在のLambdaはDynamoDBへアクセスする実装ではないため、アプリ用の明示的なDynamoDB権限付与はまだありません。

### CloudWatch Logs

Lambdaを実行すると、各Lambda関数のロググループがCloudWatch Logsに作成されます。

アプリが起動しない、APIがエラーになる、といった場合はCloudWatch LogsでLambdaの実行ログを確認します。

---

## 現在は作成しないもの

現在のCDK stackでは、以下はまだ作成しません。

- OpenAI API key用のSecrets Manager secret
- SSM Parameter Store parameter本体
- Cognitoなどの認証基盤
- API Gatewayの認証設定
- API Gatewayのレート制限設定
- `POST /ai/summaries`
- EventBridge Scheduler
- S3のアプリ用bucket
- Androidアプリの配布環境

---

## 現在の制約

- Backend APIは認証なしで公開される
- `POST /ai/chat` はOpenAI APIキー用SSM parameterが作成済みでないと失敗する
- タグ生成も仮実装であり、本物のAIタグ生成ではない
- DynamoDBテーブルは作成されるが、現在のhandlerからはまだ使われない
- サマリー生成APIはAPI契約に存在するが、CDK stackとhandlerにはまだ存在しない

---

## 課金と削除の注意

初期検証で作成される主な課金対象は、API Gateway、Lambda、DynamoDB、CloudWatch Logs、CDK bootstrap用S3 bucketです。

少量の個人検証では大きな費用になりにくい構成ですが、無料枠や予算アラートは「課金を止める仕組み」ではありません。意図しない公開や大量アクセスを避けるため、検証中はAPI URLを公開しないでください。

検証をやめる場合、`NikkiBackendStack` はCDKで削除できます。ただし `NikkiLifeLog` は `RETAIN` のため残ります。完全に片付ける場合は、残ったDynamoDBテーブルやCDK bootstrap stackの扱いも別途確認します。

---

## デプロイ前の確認

AWSにリソースを作る前に、ローカルで次を確認します。

```powershell
cd backend
pnpm install
pnpm build
pnpm synth
```

`pnpm synth` までは、アプリ本体のAWSリソースを作成しません。CloudFormation templateをローカルの `cdk.out` に生成する確認です。

---

## OpenAI APIキーのSSM登録

OpenAI Provider接続後、LambdaはAWS Systems Manager Parameter Storeの `SecureString` からOpenAI APIキーを取得します。

初期のSSM parameter名:

```text
/nikki/dev/openai/api-key
```

### AWS Consoleで作成する場合

1. AWS Consoleで `Systems Manager` を開く
2. 左メニューから `Parameter Store` を開く
3. `Create parameter` を選ぶ
4. Nameに `/nikki/dev/openai/api-key` を入力する
5. Typeで `SecureString` を選ぶ
6. KMS key sourceは初期検証ではAWS managed keyを使う
7. ValueにOpenAI APIキーを入力する
8. `Create parameter` で作成する

### AWS CLIで作成する場合

OpenAI APIキーはコマンド履歴に残りやすいため、PowerShellのプロンプトで入力してから登録します。

```powershell
$openAiApiKey = Read-Host "OpenAI API key" -AsSecureString
$plainOpenAiApiKey = [Runtime.InteropServices.Marshal]::PtrToStringBSTR(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($openAiApiKey)
)
aws ssm put-parameter `
  --name "/nikki/dev/openai/api-key" `
  --type "SecureString" `
  --value $plainOpenAiApiKey `
  --overwrite `
  --region ap-northeast-1
Remove-Variable openAiApiKey
Remove-Variable plainOpenAiApiKey
```

登録確認:

```powershell
aws ssm get-parameter `
  --name "/nikki/dev/openai/api-key" `
  --with-decryption `
  --region ap-northeast-1 `
  --query "Parameter.Name"
```

APIキーの値そのものは表示・共有しません。

### 注意

- `SecureString` は値をAWS KMSで暗号化します
- parameter名は暗号化されないため、名前に秘密情報を含めません
- 初期検証ではAWS managed key `alias/aws/ssm` を使います
- より厳密にアクセス制御したくなったら、customer managed KMS keyを検討します
- Lambdaには対象parameterへの `ssm:GetParameter` 権限だけを付与します

---

## 初回デプロイ手順

### 1. AWS CLIの認証確認

ローカルPCから対象AWSアカウントを操作できることを確認します。

```powershell
aws sts get-caller-identity
```

想定したAWSアカウントIDが返ることを確認します。

### 2. CDK bootstrap

CDKのデプロイ資材置き場とデプロイ用IAM roleを作成します。

```powershell
cd backend
pnpm cdk bootstrap
```

bootstrap後はAWS ConsoleのCloudFormationで `CDKToolkit` stackを確認できます。作成されたS3 bucketやIAM roleは、`CDKToolkit` stackの「リソース」タブから追跡します。

### 3. CDK diff

デプロイで作成・更新されるリソースを確認します。

```powershell
pnpm cdk diff
```

初回デプロイでは、API Gateway、Lambda、DynamoDB、IAM role / policyなどが追加されます。`AdministratorAccess`、`ec2:*`、`rds:*` など想定外に強い権限や高額になりやすいリソースが出ていないことを確認します。

### 4. CDK deploy

AWSへ `NikkiBackendStack` を作成します。

```powershell
pnpm cdk deploy
```

`--require-approval` により、IAM role / policyなどのセキュリティ関連変更がある場合は確認が表示されます。現在の構成では、API GatewayがLambdaを呼び出す権限、LambdaやAPI GatewayがCloudWatch Logsへログを書く権限が表示されます。

内容が想定通りなら `y` で続行します。

### 5. API URLの確認

デプロイ後、API GatewayのInvoke URLを確認します。

確認場所:

- CloudFormation > `NikkiBackendStack` > 出力
- API Gateway > 対象API > Stages > `prod` > Invoke URL

URLは次のような形式です。

```text
https://example.execute-api.ap-northeast-1.amazonaws.com/prod/
```

### 6. ヘルスチェック

`/prod/health` まで含めて呼び出します。

```powershell
Invoke-RestMethod -Method Get -Uri "https://example.execute-api.ap-northeast-1.amazonaws.com/prod/health"
```

期待するレスポンス:

```json
{
  "status": "ok"
}
```

API Gatewayの `{"message":"Missing Authentication Token"}` は、認証が足りないというより、URLのパスやHTTPメソッドが一致していない場合にも返ります。`GET /prod/health` になっているか確認します。

---

## デプロイ後のAndroid設定

CDK deploy後にAPI GatewayのURLが確定したら、Androidビルド時にBackend API URLを設定します。

継続開発では、`android/local.properties` に次の値を追加します。

```properties
nikkiApiBaseUrl=https://example.execute-api.ap-northeast-1.amazonaws.com/prod/
```

`android/local.properties` はGit管理しないローカル設定ファイルです。実際のURLはCDK deploy結果に置き換えます。

その後は、通常のDebugインストールでBackend URLがBuildConfigへ入ります。

```powershell
cd android
.\gradlew.bat installDebug
```

一時的に別URLを使いたい場合は、Gradle propertyで上書きできます。

```powershell
cd android
.\gradlew.bat installDebug -PnikkiApiBaseUrl=https://example.execute-api.ap-northeast-1.amazonaws.com/prod/
```

Backend URLの優先順位:

1. `-PnikkiApiBaseUrl=...`
2. `android/local.properties` の `nikkiApiBaseUrl`
3. 環境変数 `NIKKI_API_BASE_URL`
4. 未設定なら空文字

未設定の場合、AndroidアプリはRoom保存のみ行い、AIチャットAPI呼び出しをスキップします。

`installDebug` は接続中の実機または起動中のエミュレータへAPKをインストールします。端末がない場合は `No connected devices!` で失敗します。

端末接続を確認する場合:

```powershell
adb devices
```

ビルドだけ確認する場合:

```powershell
.\gradlew.bat assembleDebug -PnikkiApiBaseUrl=https://example.execute-api.ap-northeast-1.amazonaws.com/prod/
```

アプリから返信不要OFFでメッセージを送ると、現在の仮実装では次のような応答が返ります。

```text
ログを受け取りました: <送信した本文>
```

この応答が返れば、Android App -> API Gateway -> Lambda -> Android App の疎通が確認できています。
