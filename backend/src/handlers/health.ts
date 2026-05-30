import type {
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { jsonResponse } from "../http/json-response.js";

type HealthResponse = {
  status: "ok";
};

export const createHealthResponse = (): APIGatewayProxyStructuredResultV2 => {
  const body: HealthResponse = {
    status: "ok"
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async () =>
  createHealthResponse();
