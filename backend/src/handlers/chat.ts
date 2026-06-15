import type {
  APIGatewayProxyEventV2,
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { randomUUID } from "node:crypto";
import { openAiConfig } from "../config/openai.js";
import { MessageRole } from "../domain/index.js";
import { ApiErrorCode } from "../domain/index.js";
import type { ChatRequestDto, ChatResponseDto } from "../dto/chat.js";
import {
  apiErrorResponse,
  invalidRequestResponse
} from "../http/api-error-response.js";
import { jsonResponse } from "../http/json-response.js";
import {
  isAiTimeoutError,
  isAiProviderError
} from "../providers/ai-provider-error.js";
import { createOpenAiChatProvider } from "../providers/openai-chat-provider.js";
import { getOpenAiApiKey } from "../secrets/openai-api-key.js";

type AssistantTextProvider = (request: ChatRequestDto) => Promise<string>;

type ChatResponseOptions = {
  now?: Date;
  assistantMessageId?: string;
  assistantTextProvider?: AssistantTextProvider;
};

const defaultAssistantTextProvider = createOpenAiChatProvider({
  apiKeyProvider: getOpenAiApiKey,
  model: openAiConfig.model,
  timeoutMillis: openAiConfig.requestTimeoutMillis
});

export const createChatResponse = async (
  event: Pick<APIGatewayProxyEventV2, "body">,
  options: ChatResponseOptions = {}
): Promise<APIGatewayProxyStructuredResultV2> => {
  const parseResult = parseChatRequestBody(event.body);

  if (!parseResult.ok) {
    return invalidRequestResponse(parseResult.message);
  }

  const now = options.now ?? new Date();
  const assistantMessageId = options.assistantMessageId ?? randomUUID();
  const assistantTextProvider =
    options.assistantTextProvider ?? defaultAssistantTextProvider;
  const assistantTextResult = await requestAssistantText(
    assistantTextProvider,
    parseResult.request
  );

  if (!assistantTextResult.ok) {
    return assistantTextResult.response;
  }

  const body: ChatResponseDto = {
    message: {
      id: assistantMessageId,
      role: MessageRole.Assistant,
      text: assistantTextResult.text,
      createdAt: now.toISOString()
    }
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async (event) =>
  createChatResponse(event);

type AssistantTextResult =
  | {
      ok: true;
      text: string;
    }
  | {
      ok: false;
      response: APIGatewayProxyStructuredResultV2;
    };

const requestAssistantText = async (
  assistantTextProvider: AssistantTextProvider,
  request: ChatRequestDto
): Promise<AssistantTextResult> => {
  try {
    return {
      ok: true,
      text: await assistantTextProvider(request)
    };
  } catch (error) {
    if (isAiTimeoutError(error)) {
      logChatAiError("timeout", error, request);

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
      logChatAiError("provider_error", error, request);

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

    logChatAiError("unknown_error", error, request);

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

const logChatAiError = (
  errorType: "timeout" | "provider_error" | "unknown_error",
  error: unknown,
  request: ChatRequestDto
) => {
  console.error(
    JSON.stringify({
      event: "chat_ai_response_failed",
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

type ChatRequestParseResult =
  | {
      ok: true;
      request: ChatRequestDto;
    }
  | {
      ok: false;
      message: string;
    };

const parseChatRequestBody = (
  body: string | undefined
): ChatRequestParseResult => {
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

  if (!isChatRequestDto(parsedBody)) {
    return {
      ok: false,
      message: "Request body does not match the chat request contract."
    };
  }

  return {
    ok: true,
    request: parsedBody
  };
};

const isChatRequestDto = (value: unknown): value is ChatRequestDto => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.requestId) &&
    isNonEmptyString(value.dailyThreadId) &&
    isLogDateString(value.logDate) &&
    isNonEmptyString(value.timezone) &&
    isNonEmptyString(value.promptProfileId) &&
    isOptionalSystemPrompt(value.systemPrompt) &&
    Array.isArray(value.messages) &&
    value.messages.length > 0 &&
    value.messages.every(isChatMessageDto) &&
    isOptionalChatContextDto(value.context)
  );
};

const isChatMessageDto = (value: unknown) => {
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

const isOptionalSystemPrompt = (value: unknown): value is string | undefined =>
  value === undefined ||
  (typeof value === "string" &&
    value.trim().length > 0 &&
    value.length <= 8000);

const isLogDateString = (value: unknown): value is string =>
  typeof value === "string" && /^\d{4}-\d{2}-\d{2}$/.test(value);

const isMessageRole = (value: unknown) =>
  value === MessageRole.User ||
  value === MessageRole.Assistant ||
  value === MessageRole.System;

const isOptionalChatContextDto = (value: unknown) => {
  if (value === undefined) {
    return true;
  }

  if (!isRecord(value)) {
    return false;
  }

  return (
    Array.isArray(value.recentDailySummaries) &&
    value.recentDailySummaries.length <= 3 &&
    value.recentDailySummaries.every(isChatContextSummaryDto) &&
    Array.isArray(value.recentWeeklySummaries) &&
    value.recentWeeklySummaries.length <= 1 &&
    value.recentWeeklySummaries.every(isChatContextSummaryDto) &&
    Array.isArray(value.frequentTags) &&
    value.frequentTags.length <= 10 &&
    value.frequentTags.every(isChatContextTagDto)
  );
};

const isChatContextSummaryDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isLogDateString(value.periodStartDate) &&
    isLogDateString(value.periodEndDate) &&
    isNonEmptyString(value.body) &&
    value.body.length <= 4000 &&
    isOptionalContextText(value.aiComment)
  );
};

const isChatContextTagDto = (value: unknown) => {
  if (!isRecord(value)) {
    return false;
  }

  return (
    isNonEmptyString(value.name) &&
    typeof value.usageCount === "number" &&
    Number.isInteger(value.usageCount) &&
    value.usageCount >= 0
  );
};

const isOptionalContextText = (value: unknown): value is string | undefined =>
  value === undefined ||
  (typeof value === "string" &&
    value.trim().length > 0 &&
    value.length <= 2000);
