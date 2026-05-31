import type {
  APIGatewayProxyEventV2,
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { MessageRole } from "../domain/index.js";
import type {
  GeneratedTagDto,
  TagGenerationRequestDto,
  TagGenerationResponseDto
} from "../dto/tags.js";
import { invalidRequestResponse } from "../http/api-error-response.js";
import { jsonResponse } from "../http/json-response.js";

export const createTagGenerationResponse = (
  event: Pick<APIGatewayProxyEventV2, "body">
): APIGatewayProxyStructuredResultV2 => {
  const parseResult = parseTagGenerationRequestBody(event.body);

  if (!parseResult.ok) {
    return invalidRequestResponse(parseResult.message);
  }

  const body: TagGenerationResponseDto = {
    tags: createContractTags(parseResult.request)
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async (event) =>
  createTagGenerationResponse(event);

type TagGenerationRequestParseResult =
  | {
      ok: true;
      request: TagGenerationRequestDto;
    }
  | {
      ok: false;
      message: string;
    };

const parseTagGenerationRequestBody = (
  body: string | undefined
): TagGenerationRequestParseResult => {
  if (body == null || body.trim() === "") {
    return {
      ok: false,
      message: "Request body is required."
    };
  }

  let parsedBody: unknown;

  try {
    parsedBody = JSON.parse(body);
  } catch {
    return {
      ok: false,
      message: "Request body must be valid JSON."
    };
  }

  if (!isTagGenerationRequestDto(parsedBody)) {
    return {
      ok: false,
      message:
        "Request body does not match the tag generation request contract."
    };
  }

  return {
    ok: true,
    request: parsedBody
  };
};

const isTagGenerationRequestDto = (
  value: unknown
): value is TagGenerationRequestDto => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.requestId) &&
    isNonEmptyString(value.dailyThreadId) &&
    isLogDateString(value.logDate) &&
    Array.isArray(value.messages) &&
    value.messages.length > 0 &&
    value.messages.every(isTagMessageDto) &&
    isNonEmptyString(value.promptProfileId)
  );
};

const isTagMessageDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.id) &&
    isMessageRole(value.role) &&
    isNonEmptyString(value.text) &&
    isNonEmptyString(value.createdAt)
  );
};

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === "object" && value !== null;

const isNonEmptyString = (value: unknown): value is string =>
  typeof value === "string" && value.trim().length > 0;

const isLogDateString = (value: unknown): value is string =>
  typeof value === "string" && /^\d{4}-\d{2}-\d{2}$/.test(value);

const isMessageRole = (value: unknown) =>
  value === MessageRole.User ||
  value === MessageRole.Assistant ||
  value === MessageRole.System;

const createContractTags = (
  request: TagGenerationRequestDto
): GeneratedTagDto[] => {
  const userMessageIds = request.messages
    .filter((message) => message.role === MessageRole.User)
    .map((message) => message.id);

  return [
    {
      name: "#ログ",
      normalizedName: "ログ",
      messageIds: userMessageIds,
      confidence: 0.5
    }
  ];
};
