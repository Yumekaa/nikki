import { afterEach, describe, expect, it, vi } from "vitest";
import { MessageRole } from "../src/domain/index.js";
import {
  createOpenAiTagMessages,
  createOpenAiTagProvider
} from "../src/providers/openai-tag-provider.js";
import { AiProviderError } from "../src/providers/ai-provider-error.js";

describe("openai tag provider", () => {
  afterEach(() => {
    vi.restoreAllMocks();
  });

  it("creates OpenAI messages from tag request", () => {
    const messages = createOpenAiTagMessages(createValidTagRequest());

    expect(messages[0]).toEqual({
      role: "system",
      content: expect.stringContaining("新規タグは最大3個")
    });
    expect(messages[0].content).toContain("返却タグは最大5個");
    expect(messages[0].content).toContain(
      "本文に出てきた具体物、出来事、場所、感情、困りごと、成果、面白い固有語"
    );
    expect(messages[0].content).toContain(
      "禁止タグ: #ログ, #日記, #記録, #メモ, #今日, #雑記, #感想, #出来事。"
    );
    expect(messages[1]).toEqual({
      role: "user",
      content: expect.stringContaining("#個人開発")
    });
  });

  it("returns normalized tags from OpenAI response", async () => {
    const fetchFunction = vi.fn(async () =>
      Response.json({
        choices: [
          {
            message: {
              content: JSON.stringify({
                tags: [
                  {
                    name: "#個人開発",
                    normalizedName: "個人開発",
                    messageIds: ["message-id"],
                    confidence: 0.92
                  }
                ]
              })
            }
          }
        ]
      })
    );
    const provider = createOpenAiTagProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction
    });

    await expect(provider(createValidTagRequest())).resolves.toEqual([
      {
        name: "#個人開発",
        normalizedName: "個人開発",
        messageIds: ["message-id"],
        confidence: 0.92
      }
    ]);
    expect(fetchFunction).toHaveBeenCalledWith(
      "https://api.openai.com/v1/chat/completions",
      expect.objectContaining({
        method: "POST",
        headers: {
          authorization: "Bearer test-api-key",
          "content-type": "application/json"
        },
        body: expect.stringContaining(
          '"response_format":{"type":"json_object"}'
        )
      })
    );
  });

  it("limits new tags to three and total tags to five", async () => {
    const provider = createOpenAiTagProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () =>
        Response.json({
          choices: [
            {
              message: {
                content: JSON.stringify({
                  tags: [
                    createTagCandidate("個人開発"),
                    createTagCandidate("AWS"),
                    createTagCandidate("Android"),
                    createTagCandidate("料理"),
                    createTagCandidate("読書"),
                    createTagCandidate("散歩")
                  ]
                })
              }
            }
          ]
        })
    });

    await expect(provider(createValidTagRequest())).resolves.toEqual([
      expect.objectContaining({ normalizedName: "個人開発" }),
      expect.objectContaining({ normalizedName: "AWS" }),
      expect.objectContaining({ normalizedName: "Android" }),
      expect.objectContaining({ normalizedName: "料理" })
    ]);
  });

  it("filters generic tags from OpenAI response", async () => {
    const provider = createOpenAiTagProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () =>
        Response.json({
          choices: [
            {
              message: {
                content: JSON.stringify({
                  tags: [
                    createTagCandidate("ログ"),
                    createTagCandidate("カメムシ")
                  ]
                })
              }
            }
          ]
        })
    });

    await expect(provider(createValidTagRequest())).resolves.toEqual([
      expect.objectContaining({ normalizedName: "カメムシ" })
    ]);
  });

  it("logs raw and normalized tag responses", async () => {
    const infoSpy = vi.spyOn(console, "info").mockImplementation(() => {});
    const provider = createOpenAiTagProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () =>
        Response.json({
          choices: [
            {
              message: {
                content: JSON.stringify({
                  tags: [createTagCandidate("カメムシ")]
                })
              }
            }
          ]
        })
    });

    await provider(createValidTagRequest());

    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"event":"tag_ai_raw_response"')
    );
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"event":"tag_ai_normalized_response"')
    );
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"normalizedName":"カメムシ"')
    );
  });

  it("throws provider error when OpenAI returns non-2xx", async () => {
    const provider = createOpenAiTagProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () => new Response("{}", { status: 500 })
    });

    await expect(provider(createValidTagRequest())).rejects.toBeInstanceOf(
      AiProviderError
    );
  });
});

const createValidTagRequest = () => ({
  requestId: "request-id",
  dailyThreadId: "daily-thread-id",
  logDate: "2026-04-26",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "今日は日記アプリのAWS設定を進めた",
      createdAt: "2026-04-26T22:30:00+09:00"
    }
  ],
  existingTags: [
    {
      name: "#個人開発",
      normalizedName: "個人開発",
      usageCount: 12,
      lastUsedLogDate: "2026-04-20"
    }
  ],
  promptProfileId: "tag-default"
});

const createTagCandidate = (normalizedName: string) => ({
  name: `#${normalizedName}`,
  normalizedName,
  messageIds: ["message-id"],
  confidence: 0.8
});
