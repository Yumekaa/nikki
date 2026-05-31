import { Duration, RemovalPolicy, Stack, type StackProps } from "aws-cdk-lib";
import { LambdaIntegration, LambdaRestApi } from "aws-cdk-lib/aws-apigateway";
import { AttributeType, BillingMode, Table } from "aws-cdk-lib/aws-dynamodb";
import { Runtime } from "aws-cdk-lib/aws-lambda";
import { NodejsFunction } from "aws-cdk-lib/aws-lambda-nodejs";
import type { Construct } from "constructs";
import { tableNames } from "../infrastructure/table-names.js";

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
      timeout: Duration.seconds(15)
    });

    const tagsFunction = new NodejsFunction(this, "TagsFunction", {
      entry: "src/handlers/tags.ts",
      handler: "handler",
      runtime: Runtime.NODEJS_22_X,
      timeout: Duration.seconds(15)
    });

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
  }
}
