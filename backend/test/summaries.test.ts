import { describe, expect, it } from "vitest";
import { ApiErrorCode, MessageRole } from "../src/domain/index.js";
import { createSummaryGenerationResponse } from "../src/handlers/summaries.js";
import {
  AiProviderError,
  AiTimeoutError
} from "../src/providers/ai-provider-error.js";

describe("summaries handler", () => {
  it("returns generated summary for a valid request", async () => {
    const response = await createSummaryGenerationResponse(
      {
        body: JSON.stringify(createValidSummaryRequest())
      },
      {
        summaryProvider: async () => ({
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
        })
      }
    );

    expect(response.statusCode).toBe(200);
    expect(JSON.parse(response.body ?? "")).toEqual({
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
        ],
        generatedAt: "2026-04-27T04:10:00.000Z"
      }
    });
  });

  it("returns invalid request when body is missing", async () => {
    const response = await createSummaryGenerationResponse({});

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message: "Request body is required.",
        retryable: false
      }
    });
  });

  it("returns invalid request when required fields are missing", async () => {
    const response = await createSummaryGenerationResponse({
      body: JSON.stringify({
        requestId: "request-id"
      })
    });

    expect(response.statusCode).toBe(400);
    expect(JSON.parse(response.body ?? "")).toEqual({
      error: {
        code: ApiErrorCode.InvalidRequest,
        message:
          "Request body does not match the summary generation request contract.",
        retryable: false
      }
    });
  });

  it("returns provider error when summary provider fails", async () => {
    const response = await createSummaryGenerationResponse(
      {
        body: JSON.stringify(createValidSummaryRequest())
      },
      {
        summaryProvider: async () => {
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

  it("returns timeout error when summary provider times out", async () => {
    const response = await createSummaryGenerationResponse(
      {
        body: JSON.stringify(createValidSummaryRequest())
      },
      {
        summaryProvider: async () => {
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

const createValidSummaryRequest = () => ({
  requestId: "request-id",
  summaryType: "daily",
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
        summaryType: "daily",
        periodStartDate: "2026-04-25",
        periodEndDate: "2026-04-25",
        body: "前日は散歩の話題が多かった。",
        aiComment: "切り替えがうまくいった日でした。"
      }
    ]
  }
});
