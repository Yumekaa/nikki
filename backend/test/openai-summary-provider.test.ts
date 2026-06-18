import { describe, expect, it, vi } from "vitest";
import { MessageRole } from "../src/domain/index.js";
import {
  createOpenAiSummaryMessages,
  createOpenAiSummaryProvider
} from "../src/providers/openai-summary-provider.js";
import { AiProviderError } from "../src/providers/ai-provider-error.js";

describe("openai summary provider", () => {
  it("creates OpenAI messages from summary request", () => {
    const messages = createOpenAiSummaryMessages(createValidSummaryRequest());

    expect(messages[0]).toEqual({
      role: "system",
      content: expect.stringContaining("人生ログアプリ nikki のサマリー編集者")
    });
    expect(messages[0].content).toContain("sectionsは");
    expect(messages[0].content).toContain("今日の感情推定");
    expect(messages[1]).toEqual({
      role: "user",
      content: expect.stringContaining("#カフェ")
    });
    expect(messages[1].content).toContain("previousSummaries");
  });

  it("returns normalized summary from OpenAI response", async () => {
    const infoSpy = vi.spyOn(console, "info").mockImplementation(() => {});
    const fetchFunction = vi.fn(async () =>
      Response.json({
        choices: [
          {
            message: {
              content: JSON.stringify({
                summary: {
                  title: "カフェで集中した日",
                  body: "短い時間でも集中して作業できた日だった。",
                  aiComment: "小さくても前に進んだ感じが残っています。",
                  metrics: [
                    {
                      metricType: "topic_count",
                      label: "個人開発",
                      value: 1,
                      rank: 1
                    }
                  ],
                  sections: [
                    {
                      sectionType: "action_log",
                      title: "今日の行動ログ",
                      body: "- カフェで作業した",
                      sourceMessageIds: ["message-id"],
                      rank: 1
                    }
                  ]
                }
              })
            }
          }
        ]
      })
    );
    const provider = createOpenAiSummaryProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction,
      nowProvider: () => new Date("2026-04-27T04:10:00.000Z")
    });

    await expect(provider(createValidSummaryRequest())).resolves.toEqual({
      title: "カフェで集中した日",
      body: "短い時間でも集中して作業できた日だった。",
      aiComment: "小さくても前に進んだ感じが残っています。",
      metrics: [
        {
          metricType: "topic_count",
          label: "個人開発",
          value: 1,
          rank: 1
        }
      ],
      sections: [
        {
          sectionType: "action_log",
          title: "今日の行動ログ",
          body: "- カフェで作業した",
          sourceMessageIds: ["message-id"],
          rank: 1
        }
      ],
      generatedAt: "2026-04-27T04:10:00.000Z"
    });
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
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"event":"summary_ai_raw_response"')
    );
    expect(infoSpy).toHaveBeenCalledWith(
      expect.stringContaining('"event":"summary_ai_normalized_response"')
    );
  });

  it("throws provider error when OpenAI returns non-2xx", async () => {
    const provider = createOpenAiSummaryProvider({
      apiKeyProvider: async () => "test-api-key",
      model: "test-model",
      fetchFunction: async () => new Response("{}", { status: 500 })
    });

    await expect(provider(createValidSummaryRequest())).rejects.toBeInstanceOf(
      AiProviderError
    );
  });
});

const createValidSummaryRequest = () => ({
  requestId: "request-id",
  summaryType: "daily" as const,
  periodStartDate: "2026-04-26",
  periodEndDate: "2026-04-26",
  timezone: "Asia/Tokyo",
  promptProfileId: "summary-friendly-default",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "昼にカフェで作業した。短い時間だけど集中できた。",
      createdAt: "2026-04-26T22:30:00+09:00",
      logDate: "2026-04-26"
    }
  ],
  tags: [
    {
      name: "#カフェ",
      messageIds: ["message-id"]
    }
  ],
  context: {
    previousSummaries: [
      {
        summaryType: "daily" as const,
        periodStartDate: "2026-04-25",
        periodEndDate: "2026-04-25",
        body: "前日は散歩の話題が多かった。",
        aiComment: "切り替えがうまくいった日でした。"
      }
    ]
  }
});
