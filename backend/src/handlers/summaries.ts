import type {
  APIGatewayProxyEventV2,
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { openAiConfig } from "../config/openai.js";
import { ApiErrorCode, MessageRole } from "../domain/index.js";
import type {
  GeneratedSummaryDto,
  SummaryGenerationRequestDto,
  SummaryGenerationResponseDto,
  SummaryTypeDto
} from "../dto/summaries.js";
import {
  apiErrorResponse,
  invalidRequestResponse
} from "../http/api-error-response.js";
import { jsonResponse } from "../http/json-response.js";
import {
  isAiProviderError,
  isAiTimeoutError
} from "../providers/ai-provider-error.js";
import { createOpenAiSummaryProvider } from "../providers/openai-summary-provider.js";
import { getOpenAiApiKey } from "../secrets/openai-api-key.js";

type SummaryProvider = (
  request: SummaryGenerationRequestDto
) => Promise<GeneratedSummaryDto>;

type SummaryGenerationResponseOptions = {
  summaryProvider?: SummaryProvider;
};

const defaultSummaryProvider = createOpenAiSummaryProvider({
  apiKeyProvider: getOpenAiApiKey,
  model: openAiConfig.model,
  timeoutMillis: openAiConfig.requestTimeoutMillis
});

export const createSummaryGenerationResponse = async (
  event: Pick<APIGatewayProxyEventV2, "body">,
  options: SummaryGenerationResponseOptions = {}
): Promise<APIGatewayProxyStructuredResultV2> => {
  const parseResult = parseSummaryGenerationRequestBody(event.body);

  if (!parseResult.ok) {
    return invalidRequestResponse(parseResult.message);
  }

  const summaryResult = await requestSummary(
    options.summaryProvider ?? defaultSummaryProvider,
    parseResult.request
  );

  if (!summaryResult.ok) {
    return summaryResult.response;
  }

  const body: SummaryGenerationResponseDto = {
    summary: summaryResult.summary
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async (event) =>
  createSummaryGenerationResponse(event);

type SummaryResult =
  | {
      ok: true;
      summary: GeneratedSummaryDto;
    }
  | {
      ok: false;
      response: APIGatewayProxyStructuredResultV2;
    };

const requestSummary = async (
  summaryProvider: SummaryProvider,
  request: SummaryGenerationRequestDto
): Promise<SummaryResult> => {
  try {
    return {
      ok: true,
      summary: await summaryProvider(request)
    };
  } catch (error) {
    if (isAiTimeoutError(error)) {
      logSummaryAiError("timeout", error, request);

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
      logSummaryAiError("provider_error", error, request);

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

    logSummaryAiError("unknown_error", error, request);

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

const logSummaryAiError = (
  errorType: "timeout" | "provider_error" | "unknown_error",
  error: unknown,
  request: SummaryGenerationRequestDto
) => {
  console.error(
    JSON.stringify({
      event: "summary_ai_response_failed",
      errorType,
      errorName: error instanceof Error ? error.name : typeof error,
      errorMessage: error instanceof Error ? error.message : undefined,
      requestId: request.requestId,
      summaryType: request.summaryType,
      periodStartDate: request.periodStartDate,
      periodEndDate: request.periodEndDate,
      promptProfileId: request.promptProfileId,
      model: openAiConfig.model
    })
  );
};

type SummaryGenerationRequestParseResult =
  | {
      ok: true;
      request: SummaryGenerationRequestDto;
    }
  | {
      ok: false;
      message: string;
    };

const parseSummaryGenerationRequestBody = (
  body: string | undefined
): SummaryGenerationRequestParseResult => {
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

  if (!isSummaryGenerationRequestDto(parsedBody)) {
    return {
      ok: false,
      message:
        "Request body does not match the summary generation request contract."
    };
  }

  return {
    ok: true,
    request: parsedBody
  };
};

const isSummaryGenerationRequestDto = (
  value: unknown
): value is SummaryGenerationRequestDto => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.requestId) &&
    isSummaryType(value.summaryType) &&
    isLogDateString(value.periodStartDate) &&
    isLogDateString(value.periodEndDate) &&
    isNonEmptyString(value.timezone) &&
    isNonEmptyString(value.promptProfileId) &&
    Array.isArray(value.messages) &&
    value.messages.length > 0 &&
    value.messages.every(isSummaryMessageDto) &&
    Array.isArray(value.tags) &&
    value.tags.every(isSummaryTagDto) &&
    isOptionalSummaryContextDto(value.context)
  );
};

const isSummaryMessageDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.id) &&
    isMessageRole(value.role) &&
    isNonEmptyString(value.text) &&
    isNonEmptyString(value.createdAt) &&
    isLogDateString(value.logDate)
  );
};

const isSummaryTagDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.name) &&
    Array.isArray(value.messageIds) &&
    value.messageIds.every((messageId) => typeof messageId === "string")
  );
};

const isOptionalSummaryContextDto = (value: unknown) => {
  if (value === undefined) {
    return true;
  }

  if (!isRecord(value) || !Array.isArray(value.previousSummaries)) {
    return false;
  }

  return value.previousSummaries.every(isSummaryContextSummaryDto);
};

const isSummaryContextSummaryDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isSummaryType(value.summaryType) &&
    isLogDateString(value.periodStartDate) &&
    isLogDateString(value.periodEndDate) &&
    isNonEmptyString(value.body) &&
    isOptionalText(value.aiComment)
  );
};

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === "object" && value !== null;

const isNonEmptyString = (value: unknown): value is string =>
  typeof value === "string" && value.trim().length > 0;

const isOptionalText = (value: unknown): value is string | undefined =>
  value === undefined || typeof value === "string";

const isLogDateString = (value: unknown): value is string =>
  typeof value === "string" && /^\d{4}-\d{2}-\d{2}$/.test(value);

const isSummaryType = (value: unknown): value is SummaryTypeDto =>
  value === "daily" || value === "weekly" || value === "monthly";

const isMessageRole = (value: unknown) =>
  value === MessageRole.User ||
  value === MessageRole.Assistant ||
  value === MessageRole.System;
