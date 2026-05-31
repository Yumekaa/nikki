import { describe, expect, it } from "vitest";
import { ApiErrorCode, MessageRole } from "../src/domain/index.js";
import { createTagGenerationResponse } from "../src/handlers/tags.js";

describe("tags handler", () => {
  it("returns generated tags for a valid request", () => {
    const response = createTagGenerationResponse({
      body: JSON.stringify(createValidTagGenerationRequest())
    });

    expect(response.statusCode).toBe(200);
    expect(JSON.parse(response.body ?? "")).toEqual({
      tags: [
        {
          name: "#ログ",
          normalizedName: "ログ",
          messageIds: ["message-id"],
          confidence: 0.5
        }
      ]
    });
  });

  it("returns invalid request when body is missing", () => {
    const response = createTagGenerationResponse({});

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
    const response = createTagGenerationResponse({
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
    const response = createTagGenerationResponse({
      body: JSON.stringify({
        requestId: "request-id"
      })
    });

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message:
          "Request body does not match the tag generation request contract.",
        retryable: false
      }
    });
  });
});

const createValidTagGenerationRequest = () => ({
  requestId: "request-id",
  dailyThreadId: "daily-thread-id",
  logDate: "2026-04-26",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "今日飲んだフラペチーノが美味しかった",
      createdAt: "2026-04-26T22:30:00+09:00"
    }
  ],
  promptProfileId: "tag-default"
});
