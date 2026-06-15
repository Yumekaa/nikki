import { describe, expect, it } from "vitest";
import { MessageRole } from "../domain/index.js";
import type { ChatRequestDto } from "../dto/chat.js";
import { createOpenAiMessages } from "./openai-chat-provider.js";

describe("createOpenAiMessages", () => {
  it("includes compressed past context in the system prompt", () => {
    const messages = createOpenAiMessages(createChatRequest());

    expect(messages[0]?.role).toBe("system");
    expect(messages[0]?.content).toContain("過去コンテキスト:");
    expect(messages[0]?.content).toContain("直近日次サマリー:");
    expect(messages[0]?.content).toContain("2026-04-25..2026-04-25");
    expect(messages[0]?.content).toContain("昨日はAWSを触った。");
    expect(messages[0]?.content).toContain("頻出タグ:");
    expect(messages[0]?.content).toContain("#個人開発: 8");
    expect(messages[1]).toEqual({
      role: "user",
      content: "今日は少し疲れた"
    });
  });
});

const createChatRequest = (): ChatRequestDto => ({
  requestId: "request-id",
  dailyThreadId: "daily-thread-id",
  logDate: "2026-04-26",
  timezone: "Asia/Tokyo",
  promptProfileId: "chat-friendly-default",
  systemPrompt: "あなたは日記アプリの聞き手です。",
  messages: [
    {
      id: "message-id",
      role: MessageRole.User,
      text: "今日は少し疲れた",
      createdAt: "2026-04-26T10:00:00Z"
    }
  ],
  context: {
    recentDailySummaries: [
      {
        periodStartDate: "2026-04-25",
        periodEndDate: "2026-04-25",
        body: "昨日はAWSを触った。",
        aiComment: "地味に前進した日です。"
      }
    ],
    recentWeeklySummaries: [],
    frequentTags: [
      {
        name: "#個人開発",
        usageCount: 8
      }
    ]
  }
});
