import type { MessageRole } from "../domain/index.js";

export type ChatMessageDto = {
  id: string;
  role: MessageRole;
  text: string;
  createdAt: string;
};

export type ChatContextSummaryDto = {
  periodStartDate: string;
  periodEndDate: string;
  body: string;
  aiComment?: string;
};

export type ChatContextTagDto = {
  name: string;
  usageCount: number;
};

export type ChatContextDto = {
  recentDailySummaries: ChatContextSummaryDto[];
  recentWeeklySummaries: ChatContextSummaryDto[];
  frequentTags: ChatContextTagDto[];
};

export type ChatRequestDto = {
  requestId: string;
  dailyThreadId: string;
  logDate: string;
  timezone: string;
  promptProfileId: string;
  systemPrompt?: string;
  messages: ChatMessageDto[];
  context?: ChatContextDto;
};

export type ChatResponseDto = {
  message: ChatMessageDto;
};
