import type {
  APIGatewayProxyEventV2,
  APIGatewayProxyHandlerV2,
  APIGatewayProxyStructuredResultV2
} from "aws-lambda";
import { randomUUID } from "node:crypto";
import { MessageRole } from "../domain/index.js";
import type { ChatRequestDto, ChatResponseDto } from "../dto/chat.js";
import { invalidRequestResponse } from "../http/api-error-response.js";
import { jsonResponse } from "../http/json-response.js";

type ChatResponseOptions = {
  now?: Date;
  assistantMessageId?: string;
};

export const createChatResponse = (
  event: Pick<APIGatewayProxyEventV2, "body">,
  options: ChatResponseOptions = {}
): APIGatewayProxyStructuredResultV2 => {
  const parseResult = parseChatRequestBody(event.body);

  if (!parseResult.ok) {
    return invalidRequestResponse(parseResult.message);
  }

  const now = options.now ?? new Date();
  const assistantMessageId = options.assistantMessageId ?? randomUUID();
  const body: ChatResponseDto = {
    message: {
      id: assistantMessageId,
      role: MessageRole.Assistant,
      text: createContractAssistantText(parseResult.request),
      createdAt: now.toISOString()
    }
  };

  return jsonResponse(200, body);
};

export const handler: APIGatewayProxyHandlerV2 = async (event) =>
  createChatResponse(event);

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
    Array.isArray(value.messages) &&
    value.messages.length > 0 &&
    value.messages.every(isChatMessageDto)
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

const isLogDateString = (value: unknown): value is string =>
  typeof value === "string" && /^\d{4}-\d{2}-\d{2}$/.test(value);

const isMessageRole = (value: unknown) =>
  value === MessageRole.User ||
  value === MessageRole.Assistant ||
  value === MessageRole.System;

const createContractAssistantText = (request: ChatRequestDto) => {
  const latestUserMessage = [...request.messages]
    .reverse()
    .find((message) => message.role === MessageRole.User);

  if (latestUserMessage == null) {
    return "ログを受け取りました。";
  }

  return `ログを受け取りました: ${latestUserMessage.text}`;
};
