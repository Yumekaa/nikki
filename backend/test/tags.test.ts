import { afterEach, describe, expect, it, vi } from "vitest";
import { ApiErrorCode, MessageRole } from "../src/domain/index.js";
import { createTagGenerationResponse } from "../src/handlers/tags.js";
import {
  AiProviderError,
  AiTimeoutError
} from "../src/providers/ai-provider-error.js";

describe("tags handler", () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("returns generated tags for a valid request", async () => {
    const infoSpy = vi.spyOn(console, "info").mockImplementation(() => {});

    const response = await createTagGenerationResponse(
      {
        body: JSON.stringify(createValidTagGenerationRequest())
      },
      {
        tagProvider: async () => [
          {
            name: "#おいしい発見",
            normalizedName: "おいしい発見",
            messageIds: ["message-id"],
            confidence: 0.86
          }
        ]
      }
    );

    expect(response.statusCode).toBe(200);
    expect(JSON.parse(response.body ?? "")).toEqual({
      tags: [
        {
          name: "#おいしい発見",
          normalizedName: "おいしい発見",
          messageIds: ["message-id"],
          confidence: 0.86
        }
      ]
    });
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"event":"tag_generation_succeeded"')
    );
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"normalizedName":"おいしい発見"')
    );
  });

  it("passes existing tags to tag provider", async () => {
    const existingTags = [
      {
        name: "#個人開発",
        normalizedName: "個人開発",
        usageCount: 12,
        lastUsedLogDate: "2026-04-20"
      }
    ];
    const response = await createTagGenerationResponse(
      {
        body: JSON.stringify({
          ...createValidTagGenerationRequest(),
          existingTags
        })
      },
      {
        tagProvider: async (request) => {
          expect(request.existingTags).toEqual(existingTags);

          return [
            {
              name: "#個人開発",
              normalizedName: "個人開発",
              messageIds: ["message-id"],
              confidence: 0.9
            }
          ];
        }
      }
    );

    expect(response.statusCode).toBe(200);
  });

  it("returns invalid request when body is missing", async () => {
    const response = await createTagGenerationResponse({});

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
    const response = await createTagGenerationResponse({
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
    const response = await createTagGenerationResponse({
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

  it("returns provider error when tag provider fails", async () => {
    const response = await createTagGenerationResponse(
      {
        body: JSON.stringify(createValidTagGenerationRequest())
      },
      {
        tagProvider: async () => {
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

  it("returns timeout error when tag provider times out", async () => {
    const response = await createTagGenerationResponse(
      {
        body: JSON.stringify(createValidTagGenerationRequest())
      },
      {
        tagProvider: async () => {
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
  existingTags: [
    {
      name: "#おいしい発見",
      normalizedName: "おいしい発見",
      usageCount: 3,
      lastUsedLogDate: "2026-04-20"
    }
  ],
  promptProfileId: "tag-default"
});
