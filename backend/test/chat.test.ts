import { describe, expect, it } from "vitest";
import { ApiErrorCode, MessageRole } from "../src/domain/index.js";
import { createChatResponse } from "../src/handlers/chat.js";
import {
  AiProviderError,
  AiTimeoutError
} from "../src/providers/ai-provider-error.js";

describe("chat handler", () => {
  it("returns assistant message for a valid request", async () => {
    const response = await createChatResponse(
      {
        body: JSON.stringify(createValidChatRequest())
      },
      {
        assistantMessageId: "assistant-message-id",
        now: new Date("2026-04-26T13:30:05.000Z"),
        assistantTextProvider: async () => "OpenAIからの返答です。"
      }
    );

    expect(response.statusCode).toBe(200);
    expect(JSON.parse(response.body ?? "")).toEqual({
      message: {
        id: "assistant-message-id",
        role: MessageRole.Assistant,
        text: "OpenAIからの返答です。",
        createdAt: "2026-04-26T13:30:05.000Z"
      }
    });
  });

  it("returns invalid request when body is missing", async () => {
    const response = await createChatResponse({});

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body is required.",
        retryable: false
      }
    });
  });

  it("returns invalid request when body is not JSON", async () => {
    const response = await createChatResponse({
      body: "{"
    });

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body must be valid JSON.",
        retryable: false
      }
    });
  });

  it("returns invalid request when required fields are missing", async () => {
    const response = await createChatResponse({
      body: JSON.stringify({
        requestId: "request-id"
      })
    });

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body does not match the chat request contract.",
        retryable: false
      }
    });
  });

  it("returns invalid request when system prompt is blank", async () => {
    const response = await createChatResponse({
      body: JSON.stringify({
        ...createValidChatRequest(),
        systemPrompt: " "
      })
    });

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body does not match the chat request contract.",
        retryable: false
      }
    });
  });

  it("returns provider error when assistant provider fails", async () => {
    const response = await createChatResponse(
      {
        body: JSON.stringify(createValidChatRequest())
      },
      {
        assistantTextProvider: async () => {
          throw new AiProviderError();
        }
      }
    );

    expect(response.statusCode).toBe(502);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.AiProviderError,
        message: "AI provider request failed.",
        retryable: true
      }
    });
  });

  it("returns timeout error when assistant provider times out", async () => {
    const response = await createChatResponse(
      {
        body: JSON.stringify(createValidChatRequest())
      },
      {
        assistantTextProvider: async () => {
          throw new AiTimeoutError();
        }
      }
    );

    expect(response.statusCode).toBe(504);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.AiTimeout,
        message: "AI response timed out.",
        retryable: true
      }
    });
  });
});

const createValidChatRequest = () => ({
  requestId: "request-id",
  dailyThreadId: "daily-thread-id",
  logDate: "2026-04-26",
  timezone: "Asia/Tokyo",
  promptProfileId: "chat-friendly-default",
  systemPrompt: "カスタム基本方針",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "今日飲んだフラペチーノが美味しかった",
      createdAt: "2026-04-26T22:30:00+09:00"
    }
  ]
});
