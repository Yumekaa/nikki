import { describe, expect, it } from "vitest";
import { ApiErrorCode, MessageRole } from "../src/domain/index.js";
import { createChatResponse } from "../src/handlers/chat.js";

describe("chat handler", () => {
  it("returns assistant message for a valid request", () => {
    const response = createChatResponse(
      {
        body: JSON.stringify(createValidChatRequest())
      },
      {
        assistantMessageId: "assistant-message-id",
        now: new Date("2026-04-26T13:30:05.000Z")
      }
    );

    expect(response.statusCode).toBe(200);
    expect(JSON.parse(response.body ?? "")).toEqual({
      message: {
        id: "assistant-message-id",
        role: MessageRole.Assistant,
        text: "ログを受け取りました: 今日飲んだフラペチーノが美味しかった",
        createdAt: "2026-04-26T13:30:05.000Z"
      }
    });
  });

  it("returns invalid request when body is missing", () => {
    const response = createChatResponse({});

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body is required.",
        retryable: false
      }
    });
  });

  it("returns invalid request when body is not JSON", () => {
    const response = createChatResponse({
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

  it("returns invalid request when required fields are missing", () => {
    const response = createChatResponse({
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
});

const createValidChatRequest = () => ({
  requestId: "request-id",
  dailyThreadId: "daily-thread-id",
  logDate: "2026-04-26",
  timezone: "Asia/Tokyo",
  promptProfileId: "friendly-default",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "今日飲んだフラペチーノが美味しかった",
      createdAt: "2026-04-26T22:30:00+09:00"
    }
  ]
});
