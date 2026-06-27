import {
  DEFAULT_CHAT_SYSTEM_PROMPT,
  getChatPromptProfile,
  MessageRole
} from "../domain/index.js";
import type { ChatRequestDto } from "../dto/chat.js";
import { AiProviderError, AiTimeoutError } from "./ai-provider-error.js";

type FetchFunction = typeof fetch;

export type OpenAiChatProviderOptions = {
  apiKeyProvider: () => Promise<string>;
  model: string;
  fetchFunction?: FetchFunction;
  timeoutMillis?: number;
};

type OpenAiChatCompletionResponse = {
  choices?: Array<{
    message?: {
      content?: unknown;
    };
  }>;
};

type OpenAiChatMessage = {
  role: "system" | "user" | "assistant";
  content: string;
};

const OPENAI_CHAT_COMPLETIONS_URL =
  "https://api.openai.com/v1/chat/completions";

const DEFAULT_TIMEOUT_MILLIS = 12_000;
const CHAT_MARKDOWN_OUTPUT_INSTRUCTION =
  "返答ではMarkdownを使ってよいです。ただし使う記法は、箇条書き、引用、太字、段落・改行までにしてください。見出し、表、画像、リンク、コードブロック、タスクリスト、インラインHTMLは使わないでください。";

export const createOpenAiChatProvider = ({
  apiKeyProvider,
  model,
  fetchFunction = fetch,
  timeoutMillis = DEFAULT_TIMEOUT_MILLIS
}: OpenAiChatProviderOptions) => {
  return async (request: ChatRequestDto): Promise<string> => {
    const apiKey = await apiKeyProvider();
    const abortController = new AbortController();
    const timeout = setTimeout(() => {
      abortController.abort();
    }, timeoutMillis);

    try {
      const response = await fetchFunction(OPENAI_CHAT_COMPLETIONS_URL, {
        method: "POST",
        headers: {
          authorization: `Bearer ${apiKey}`,
          "content-type": "application/json"
        },
        body: JSON.stringify({
          model,
          messages: createOpenAiMessages(request),
          n: 1
        }),
        signal: abortController.signal
      });

      if (!response.ok) {
        throw new AiProviderError(`OpenAI API returned ${response.status}.`);
      }

      return parseAssistantText(await response.json());
    } catch (error) {
      if (isAbortError(error)) {
        throw new AiTimeoutError();
      }

      if (error instanceof AiProviderError) {
        throw error;
      }

      throw new AiProviderError();
    } finally {
      clearTimeout(timeout);
    }
  };
};

export const createOpenAiMessages = (
  request: ChatRequestDto
): OpenAiChatMessage[] => [
  {
    role: "system",
    content: createSystemPrompt(request)
  },
  ...request.messages.map(toOpenAiChatMessage)
];

const createSystemPrompt = (request: ChatRequestDto) => {
  const promptProfile = getChatPromptProfile(request.promptProfileId);
  const baseSystemPrompt =
    request.systemPrompt?.trim() ?? DEFAULT_CHAT_SYSTEM_PROMPT;

  return [
    baseSystemPrompt,
    "",
    promptProfile.toneInstruction,
    CHAT_MARKDOWN_OUTPUT_INSTRUCTION,
    "",
    "以下は内部情報です。ユーザーにそのまま説明しないでください。",
    `logDate=${request.logDate}`,
    `timezone=${request.timezone}`,
    `promptProfileId=${request.promptProfileId}`,
    `appliedPromptProfileId=${promptProfile.id}`,
    "",
    createContextPromptSection(request)
  ].join("\n");
};

const createContextPromptSection = (request: ChatRequestDto) => {
  if (request.context == null) {
    return "過去コンテキスト: なし";
  }

  const sections = [
    "過去コンテキスト:",
    formatSummarySection(
      "直近日次サマリー",
      request.context.recentDailySummaries
    ),
    formatSummarySection(
      "直近週次サマリー",
      request.context.recentWeeklySummaries
    ),
    formatTagSection(request.context.frequentTags)
  ].filter((section) => section.trim().length > 0);

  return sections.join("\n");
};

const formatSummarySection = (
  title: string,
  summaries: NonNullable<ChatRequestDto["context"]>["recentDailySummaries"]
) => {
  if (summaries.length === 0) {
    return `${title}: なし`;
  }

  return [
    `${title}:`,
    ...summaries.map((summary) =>
      [
        `- ${summary.periodStartDate}..${summary.periodEndDate}`,
        summary.aiComment == null
          ? undefined
          : `  aiComment: ${summary.aiComment}`
      ]
        .filter((line): line is string => line != null)
        .join("\n")
    )
  ].join("\n");
};

const formatTagSection = (
  tags: NonNullable<ChatRequestDto["context"]>["frequentTags"]
) => {
  if (tags.length === 0) {
    return "頻出タグ: なし";
  }

  return [
    "頻出タグ:",
    ...tags.map((tag) => `- ${tag.name}: ${tag.usageCount}`)
  ].join("\n");
};

const toOpenAiChatMessage = (
  message: ChatRequestDto["messages"][number]
): OpenAiChatMessage => ({
  role: message.role === MessageRole.Assistant ? "assistant" : "user",
  content: message.text
});

const parseAssistantText = (body: unknown): string => {
  if (!isOpenAiChatCompletionResponse(body)) {
    throw new AiProviderError("OpenAI API response did not match schema.");
  }

  const content = body.choices?.[0]?.message?.content;

  if (typeof content !== "string" || content.trim() === "") {
    throw new AiProviderError("OpenAI API response did not include text.");
  }

  return content;
};

const isOpenAiChatCompletionResponse = (
  value: unknown
): value is OpenAiChatCompletionResponse =>
  typeof value === "object" && value !== null;

const isAbortError = (error: unknown) =>
  error instanceof DOMException
    ? error.name === "AbortError"
    : error instanceof Error && error.name === "AbortError";
