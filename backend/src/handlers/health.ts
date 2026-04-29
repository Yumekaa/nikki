import type {
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";

type HealthResponse = {
  status: "ok";
};

export const createHealthResponse = (): APIGatewayProxyStructuredResultV2 => {
  const body: HealthResponse = {
    status: "ok"
  };

  return {
    statusCode: 200,
    headers: {
      "content-type": "application/json"
    },
    body: JSON.stringify(body)
  };
};

export const handler: APIGatewayProxyHandlerV2 = async () =>
  createHealthResponse();
