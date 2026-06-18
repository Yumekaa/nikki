import type { MessageRole } from "../domain/index.js";

export type SummaryTypeDto = "daily" | "weekly" | "monthly";

export type SummaryGenerationMessageDto = {
  id: string;
  role: MessageRole;
  text: string;
  createdAt: string;
  logDate: string;
};

export type SummaryGenerationTagDto = {
  name: string;
  messageIds: string[];
};

export type SummaryGenerationContextSummaryDto = {
  summaryType: SummaryTypeDto;
  periodStartDate: string;
  periodEndDate: string;
  body: string;
  aiComment?: string;
};

export type SummaryGenerationRequestDto = {
  requestId: string;
  summaryType: SummaryTypeDto;
  periodStartDate: string;
  periodEndDate: string;
  timezone: string;
  promptProfileId: string;
  messages: SummaryGenerationMessageDto[];
  tags: SummaryGenerationTagDto[];
  context?: {
    previousSummaries: SummaryGenerationContextSummaryDto[];
  };
};

export type GeneratedSummaryMetricDto = {
  metricType: string;
  label: string;
  value: number;
  rank: number;
};

export type GeneratedSummarySectionDto = {
  sectionType: string;
  title: string;
  body: string;
  sourceMessageIds: string[];
  rank: number;
};

export type GeneratedSummaryDto = {
  title: string;
  body: string;
  aiComment: string;
  metrics: GeneratedSummaryMetricDto[];
  sections: GeneratedSummarySectionDto[];
  generatedAt: string;
};

export type SummaryGenerationResponseDto = {
  summary: GeneratedSummaryDto;
};
