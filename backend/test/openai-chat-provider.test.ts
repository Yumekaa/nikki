import { describe, expect, it, vi } from "vitest";
import { MessageRole } from "../src/domain/index.js";
import {
  createOpenAiChatProvider,
  createOpenAiMessages
} from "../src/providers/openai-chat-provider.js";
import { AiProviderError } from "../src/providers/ai-provider-error.js";

describe("openai chat provider", () => {
  it("creates OpenAI messages from chat request", () => {
    const messages = createOpenAiMessages(createValidChatRequest());

    expect(messages[0]).toMatchObject({
      role: "system"
    });
    expect(messages.slice(1)).toEqual([
      {
        role: "user",
        content: "今日飲んだフラペチーノが美味しかった"
      },
      {
        role: "assistant",
        content: "それはいい日だね。"
      }
    ]);
  });

  it("returns assistant text from OpenAI response", async () => {
    const fetchFunction = vi.fn(async () =>
      Response.json({
        choices: [
          {
            message: {
              content: "OpenAIの返答です。"
            }
          }
        ]
      })
    );
    const provider = createOpenAiChatProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction
    });

    await expect(provider(createValidChatRequest())).resolves.toBe(
      "OpenAIの返答です。"
    );
    expect(fetchFunction).toHaveBeenCalledWith(
      "https://api.openai.com/v1/chat/completions",
      expect.objectContaining({
        method: "POST",
        headers: {
          authorization: "Bearer test-api-key",
          "content-type": "application/json"
        },
        body: expect.stringContaining('"model":"test-model"')
      })
    );
  });

  it("throws provider error when OpenAI returns non-2xx", async () => {
    const provider = createOpenAiChatProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () => new Response("{}", { status: 500 })
    });

    await expect(provider(createValidChatRequest())).rejects.toBeInstanceOf(
      AiProviderError
    );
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
    },
    {
      id: "assistant-message-id",
      role: MessageRole.Assistant,
      text: "それはいい日だね。",
      createdAt: "2026-04-26T22:30:05+09:00"
    }
  ]
});
