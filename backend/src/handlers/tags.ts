import type {
  APIGatewayProxyEventV2,
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { openAiConfig } from "../config/openai.js";
import { MessageRole } from "../domain/index.js";
import { ApiErrorCode } from "../domain/index.js";
import type {
  ExistingTagDto,
  GeneratedTagDto,
  TagGenerationRequestDto,
  TagGenerationResponseDto
} from "../dto/tags.js";
import {
  apiErrorResponse,
  invalidRequestResponse
} from "../http/api-error-response.js";
import { jsonResponse } from "../http/json-response.js";
import {
  isAiProviderError,
  isAiTimeoutError
} from "../providers/ai-provider-error.js";
import { createOpenAiTagProvider } from "../providers/openai-tag-provider.js";
import { getOpenAiApiKey } from "../secrets/openai-api-key.js";

type TagProvider = (
  request: TagGenerationRequestDto
) => Promise<GeneratedTagDto[]>;

type TagGenerationResponseOptions = {
  tagProvider?: TagProvider;
};

const defaultTagProvider = createOpenAiTagProvider({
  apiKeyProvider: getOpenAiApiKey,
  model: openAiConfig.model,
  timeoutMillis: openAiConfig.requestTimeoutMillis
});

export const createTagGenerationResponse = async (
  event: Pick<APIGatewayProxyEventV2, "body">,
  options: TagGenerationResponseOptions = {}
): Promise<APIGatewayProxyStructuredResultV2> => {
  const parseResult = parseTagGenerationRequestBody(event.body);

  if (!parseResult.ok) {
    return invalidRequestResponse(parseResult.message);
  }

  const tagResult = await requestTags(
    options.tagProvider ?? defaultTagProvider,
    parseResult.request
  );

  if (!tagResult.ok) {
    return tagResult.response;
  }

  logTagGenerationSucceeded(parseResult.request, tagResult.tags);

  const body: TagGenerationResponseDto = {
    tags: tagResult.tags
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async (event) =>
  createTagGenerationResponse(event);

type TagResult =
  | {
      ok: true;
      tags: GeneratedTagDto[];
    }
  | {
      ok: false;
      response: APIGatewayProxyStructuredResultV2;
    };

const requestTags = async (
  tagProvider: TagProvider,
  request: TagGenerationRequestDto
): Promise<TagResult> => {
  try {
    return {
      ok: true,
      tags: await tagProvider(request)
    };
  } catch (error) {
    if (isAiTimeoutError(error)) {
      logTagAiError("timeout", error, request);

      return {
        ok: false,
        response: apiErrorResponse(
          504,
          ApiErrorCode.AiTimeout,
          "AI response timed out.",
          true
        )
      };
    }

    if (isAiProviderError(error) || error instanceof Error) {
      logTagAiError("provider_error", error, request);

      return {
        ok: false,
        response: apiErrorResponse(
          502,
          ApiErrorCode.AiProviderError,
          "AI provider request failed.",
          true
        )
      };
    }

    logTagAiError("unknown_error", error, request);

    return {
      ok: false,
      response: apiErrorResponse(
        500,
        ApiErrorCode.InternalError,
        "Internal server error.",
        true
      )
    };
  }
};

const logTagAiError = (
  errorType: "timeout" | "provider_error" | "unknown_error",
  error: unknown,
  request: TagGenerationRequestDto
) => {
  console.error(
    JSON.stringify({
      event: "tag_ai_response_failed",
      errorType,
      errorName: error instanceof Error ? error.name : typeof error,
      errorMessage: error instanceof Error ? error.message : undefined,
      requestId: request.requestId,
      logDate: request.logDate,
      promptProfileId: request.promptProfileId,
      model: openAiConfig.model
    })
  );
};

const logTagGenerationSucceeded = (
  request: TagGenerationRequestDto,
  tags: GeneratedTagDto[]
) => {
  console.info(
    JSON.stringify({
      event: "tag_generation_succeeded",
      requestId: request.requestId,
      logDate: request.logDate,
      promptProfileId: request.promptProfileId,
      model: openAiConfig.model,
      tags
    })
  );
};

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
    isOptionalExistingTags(value.existingTags) &&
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

const isOptionalExistingTags = (
  value: unknown
): value is ExistingTagDto[] | undefined =>
  value === undefined ||
  (Array.isArray(value) && value.every(isExistingTagDto));

const isExistingTagDto = (value: unknown): value is ExistingTagDto => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.name) &&
    isNonEmptyString(value.normalizedName) &&
    isOptionalNonNegativeNumber(value.usageCount) &&
    isOptionalLogDateString(value.lastUsedLogDate)
  );
};

const isOptionalNonNegativeNumber = (
  value: unknown
): value is number | undefined =>
  value === undefined || (typeof value === "number" && value >= 0);

const isOptionalLogDateString = (value: unknown): value is string | undefined =>
  value === undefined || isLogDateString(value);
