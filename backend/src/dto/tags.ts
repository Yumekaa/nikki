import type { MessageRole } from "../domain/index.js";

export type TagMessageDto = {
  id: string;
  role: MessageRole;
  text: string;
  createdAt: string;
};

export type TagGenerationRequestDto = {
  requestId: string;
  dailyThreadId: string;
  logDate: string;
  messages: TagMessageDto[];
  existingTags?: ExistingTagDto[];
  promptProfileId: string;
};

export type ExistingTagDto = {
  name: string;
  normalizedName: string;
  usageCount?: number;
  lastUsedLogDate?: string;
};

export type GeneratedTagDto = {
  name: string;
  normalizedName: string;
  messageIds: string[];
  confidence: number;
};

export type TagGenerationResponseDto = {
  tags: GeneratedTagDto[];
};
