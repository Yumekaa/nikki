import {
  ArnFormat,
  Duration,
  RemovalPolicy,
  Stack,
  type StackProps
} from "aws-cdk-lib";
import { LambdaIntegration, LambdaRestApi } from "aws-cdk-lib/aws-apigateway";
import { AttributeType, BillingMode, Table } from "aws-cdk-lib/aws-dynamodb";
import { PolicyStatement } from "aws-cdk-lib/aws-iam";
import { Runtime } from "aws-cdk-lib/aws-lambda";
import { NodejsFunction } from "aws-cdk-lib/aws-lambda-nodejs";
import type { Construct } from "constructs";
import { tableNames } from "../infrastructure/table-names.js";

const openAiApiKeyParameterName = "/nikki/dev/openai/api-key";
const openAiApiKeyParameterResourceName = openAiApiKeyParameterName.slice(1);
const openAiModel = "gpt-5.2";
const summaryOpenAiRequestTimeoutMillis = "55000";

export class NikkiBackendStack extends Stack {
  constructor(scope: Construct, id: string, props?: StackProps) {
    super(scope, id, props);

    new Table(this, "LifeLogTable", {
      tableName: tableNames.lifeLog,
      partitionKey: {
        name: "pk",
        type: AttributeType.STRING
      },
      sortKey: {
        name: "sk",
        type: AttributeType.STRING
      },
      billingMode: BillingMode.PAY_PER_REQUEST,
      removalPolicy: RemovalPolicy.RETAIN
    });

    const healthFunction = new NodejsFunction(this, "HealthFunction", {
      entry: "src/handlers/health.ts",
      handler: "handler",
      runtime: Runtime.NODEJS_22_X,
      timeout: Duration.seconds(5)
    });

    const chatFunction = new NodejsFunction(this, "ChatFunction", {
      entry: "src/handlers/chat.ts",
      handler: "handler",
      runtime: Runtime.NODEJS_22_X,
      timeout: Duration.seconds(15),
      environment: {
        OPENAI_API_KEY_PARAMETER_NAME: openAiApiKeyParameterName,
        OPENAI_MODEL: openAiModel
      }
    });
    const openAiApiKeyParameterArn = this.formatArn({
      service: "ssm",
      resource: "parameter",
      resourceName: openAiApiKeyParameterResourceName,
      arnFormat: ArnFormat.SLASH_RESOURCE_NAME
    });

    const grantOpenAiApiKeyParameterRead = (lambdaFunction: NodejsFunction) => {
      lambdaFunction.addToRolePolicy(
        new PolicyStatement({
          actions: ["ssm:GetParameter"],
          resources: [openAiApiKeyParameterArn]
        })
      );
      lambdaFunction.addToRolePolicy(
        new PolicyStatement({
          actions: ["kms:Decrypt"],
          resources: ["*"],
          conditions: {
            StringEquals: {
              "kms:ViaService": `ssm.${Stack.of(this).region}.amazonaws.com`,
              "kms:EncryptionContext:PARAMETER_ARN": openAiApiKeyParameterArn
            }
          }
        })
      );
    };

    grantOpenAiApiKeyParameterRead(chatFunction);

    const tagsFunction = new NodejsFunction(this, "TagsFunction", {
      entry: "src/handlers/tags.ts",
      handler: "handler",
      runtime: Runtime.NODEJS_22_X,
      timeout: Duration.seconds(15),
      environment: {
        OPENAI_API_KEY_PARAMETER_NAME: openAiApiKeyParameterName,
        OPENAI_MODEL: openAiModel
      }
    });
    grantOpenAiApiKeyParameterRead(tagsFunction);

    const summariesFunction = new NodejsFunction(this, "SummariesFunction", {
      entry: "src/handlers/summaries.ts",
      handler: "handler",
      runtime: Runtime.NODEJS_22_X,
      timeout: Duration.seconds(60),
      environment: {
        OPENAI_API_KEY_PARAMETER_NAME: openAiApiKeyParameterName,
        OPENAI_MODEL: openAiModel,
        OPENAI_REQUEST_TIMEOUT_MILLIS: summaryOpenAiRequestTimeoutMillis
      }
    });
    grantOpenAiApiKeyParameterRead(summariesFunction);

    const api = new LambdaRestApi(this, "NikkiApi", {
      handler: healthFunction,
      proxy: false
    });

    api.root.addResource("health").addMethod("GET");
    const aiResource = api.root.addResource("ai");
    aiResource
      .addResource("chat")
      .addMethod("POST", new LambdaIntegration(chatFunction));
    aiResource
      .addResource("tags")
      .addMethod("POST", new LambdaIntegration(tagsFunction));
    aiResource
      .addResource("summaries")
      .addMethod("POST", new LambdaIntegration(summariesFunction));
  }
}
