import type { MessageRole } from "../domain/index.js";

export type ChatMessageDto = {
  id: string;
  role: MessageRole;
  text: string;
  createdAt: string;
};

export type ChatRequestDto = {
  requestId: string;
  dailyThreadId: string;
  logDate: string;
  timezone: string;
  promptProfileId: string;
  systemPrompt?: string;
  messages: ChatMessageDto[];
};

export type ChatResponseDto = {
  message: ChatMessageDto;
};
