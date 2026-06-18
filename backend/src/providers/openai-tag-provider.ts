import { MessageRole } from "../domain/index.js";
import type { GeneratedTagDto, TagGenerationRequestDto } from "../dto/tags.js";
import { AiProviderError, AiTimeoutError } from "./ai-provider-error.js";

type FetchFunction = typeof fetch;

export type OpenAiTagProviderOptions = {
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

type OpenAiTagResponse = {
  tags?: unknown;
};

type OpenAiTagCandidate = {
  name: string;
  normalizedName: string;
  messageIds: string[];
  confidence: number;
};

type OpenAiChatMessage = {
  role: "system" | "user";
  content: string;
};

const OPENAI_CHAT_COMPLETIONS_URL =
  "https://api.openai.com/v1/chat/completions";

const DEFAULT_TIMEOUT_MILLIS = 12_000;
const MAX_TAGS = 5;
const MAX_NEW_TAGS = 3;
const GENERIC_TAG_NORMALIZED_NAMES = new Set([
  "ログ",
  "日記",
  "記録",
  "メモ",
  "今日",
  "雑記",
  "感想",
  "出来事"
]);

export const createOpenAiTagProvider = ({
  apiKeyProvider,
  model,
  fetchFunction = fetch,
  timeoutMillis = DEFAULT_TIMEOUT_MILLIS
}: OpenAiTagProviderOptions) => {
  return async (
    request: TagGenerationRequestDto
  ): Promise<GeneratedTagDto[]> => {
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
          messages: createOpenAiTagMessages(request),
          n: 1,
          response_format: { type: "json_object" }
        }),
        signal: abortController.signal
      });

      if (!response.ok) {
        throw new AiProviderError(`OpenAI API returned ${response.status}.`);
      }

      return parseGeneratedTags(await response.json(), request, model);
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

export const createOpenAiTagMessages = (
  request: TagGenerationRequestDto
): OpenAiChatMessage[] => [
  {
    role: "system",
    content: createTagSystemPrompt(request)
  },
  {
    role: "user",
    content: JSON.stringify({
      logDate: request.logDate,
      messages: request.messages.map((message) => ({
        id: message.id,
        role: message.role,
        text: message.text,
        createdAt: message.createdAt
      })),
      existingTags: request.existingTags ?? []
    })
  }
];

const createTagSystemPrompt = (request: TagGenerationRequestDto) =>
  [
    "あなたは人生ログアプリ nikki のタグ生成器です。",
    "ユーザーの生ログをあとから見返しやすく、少し楽しくするためのタグを生成してください。",
    "",
    "出力は必ずJSONオブジェクトのみです。Markdownや説明文は出力しないでください。",
    '形式: {"tags":[{"name":"#タグ名","normalizedName":"タグ名","messageIds":["message-id"],"confidence":0.86}]}',
    "",
    "ルール:",
    "- 返却タグは最大5個です。",
    "- existingTagsで表現できる場合は、なるべく既存タグを再利用してください。",
    "- ただし既存タグでも汎用すぎるタグは使わないでください。",
    "- 新規タグは最大3個までです。",
    "- 同じ意味のタグや表記ゆれを複数返さないでください。",
    "- nameは必ず#から始めてください。",
    "- normalizedNameは#を含めないでください。",
    "- messageIdsには根拠になったユーザーMessage IDだけを入れてください。",
    "- confidenceは0から1の数値にしてください。",
    "- 一時的すぎる単語より、あとで探す手がかりになる粒度を優先してください。",
    "- 本文に出てきた具体物、出来事、場所、感情、困りごと、成果、面白い固有語を優先してください。",
    "- 生活のネタになる単語がある場合は、抽象化しすぎず拾ってください。",
    "- 禁止タグ: #ログ, #日記, #記録, #メモ, #今日, #雑記, #感想, #出来事。",
    "- 悪い例: #ログ, #日記, #気持ち, #生活。",
    "- 良い例: #カメムシ, #仕事, #未完了タスク, #家の不安, #最悪な日。",
    "",
    "内部情報:",
    `requestId=${request.requestId}`,
    `logDate=${request.logDate}`,
    `promptProfileId=${request.promptProfileId}`
  ].join("\n");

const parseGeneratedTags = (
  body: unknown,
  request: TagGenerationRequestDto,
  model: string
): GeneratedTagDto[] => {
  if (!isOpenAiChatCompletionResponse(body)) {
    throw new AiProviderError("OpenAI API response did not match schema.");
  }

  const content = body.choices?.[0]?.message?.content;

  if (typeof content !== "string" || content.trim() === "") {
    throw new AiProviderError("OpenAI API response did not include tags.");
  }

  logOpenAiTagRawResponse({
    request,
    model,
    rawContent: content
  });

  const parsedContent = parseJsonContent(content);

  if (!isOpenAiTagResponse(parsedContent)) {
    throw new AiProviderError("OpenAI tag response did not match schema.");
  }

  const normalizedTags = normalizeGeneratedTags(parsedContent.tags, request);

  logOpenAiTagNormalizedResponse({
    request,
    model,
    tags: normalizedTags
  });

  return normalizedTags;
};

const parseJsonContent = (content: string): unknown => {
  const trimmed = content.trim();
  const withoutFence = trimmed
    .replace(/^```json\s*/i, "")
    .replace(/^```\s*/i, "")
    .replace(/\s*```$/i, "")
    .trim();

  try {
    return JSON.parse(withoutFence);
  } catch {
    throw new AiProviderError("OpenAI tag response was not valid JSON.");
  }
};

const normalizeGeneratedTags = (
  tags: unknown,
  request: TagGenerationRequestDto
): GeneratedTagDto[] => {
  if (!Array.isArray(tags)) {
    throw new AiProviderError("OpenAI tag response did not include tag list.");
  }

  const userMessageIds = new Set(
    request.messages
      .filter((message) => message.role === MessageRole.User)
      .map((message) => message.id)
  );
  const existingNormalizedNames = new Set(
    (request.existingTags ?? []).map((tag) =>
      normalizeTagName(tag.normalizedName)
    )
  );
  const seenNormalizedNames = new Set<string>();
  let newTagCount = 0;
  const normalizedTags: GeneratedTagDto[] = [];

  for (const tag of tags) {
    if (!isOpenAiTagCandidate(tag) || normalizedTags.length >= MAX_TAGS) {
      continue;
    }

    const normalizedName = normalizeTagName(tag.normalizedName || tag.name);

    if (
      normalizedName === "" ||
      seenNormalizedNames.has(normalizedName) ||
      isGenericTagName(normalizedName)
    ) {
      continue;
    }

    const isExistingTag = existingNormalizedNames.has(normalizedName);

    if (!isExistingTag) {
      if (newTagCount >= MAX_NEW_TAGS) {
        continue;
      }

      newTagCount += 1;
    }

    const messageIds = tag.messageIds.filter((messageId) =>
      userMessageIds.has(messageId)
    );

    if (messageIds.length === 0) {
      continue;
    }

    seenNormalizedNames.add(normalizedName);
    normalizedTags.push({
      name: `#${normalizedName}`,
      normalizedName,
      messageIds,
      confidence: clampConfidence(tag.confidence)
    });
  }

  if (normalizedTags.length === 0) {
    throw new AiProviderError(
      "OpenAI tag response did not include valid tags."
    );
  }

  return normalizedTags;
};

const normalizeTagName = (tagName: string) =>
  tagName.trim().replace(/^#+/, "").replace(/\s+/g, " ");

const isGenericTagName = (normalizedName: string) =>
  GENERIC_TAG_NORMALIZED_NAMES.has(normalizedName);

const logOpenAiTagRawResponse = ({
  request,
  model,
  rawContent
}: {
  request: TagGenerationRequestDto;
  model: string;
  rawContent: string;
}) => {
  console.info(
    JSON.stringify({
      event: "tag_ai_raw_response",
      requestId: request.requestId,
      logDate: request.logDate,
      promptProfileId: request.promptProfileId,
      model,
      rawContent
    })
  );
};

const logOpenAiTagNormalizedResponse = ({
  request,
  model,
  tags
}: {
  request: TagGenerationRequestDto;
  model: string;
  tags: GeneratedTagDto[];
}) => {
  console.info(
    JSON.stringify({
      event: "tag_ai_normalized_response",
      requestId: request.requestId,
      logDate: request.logDate,
      promptProfileId: request.promptProfileId,
      model,
      tags
    })
  );
};

const clampConfidence = (confidence: number) =>
  Math.min(1, Math.max(0, confidence));

const isOpenAiChatCompletionResponse = (
  value: unknown
): value is OpenAiChatCompletionResponse =>
  typeof value === "object" && value !== null;

const isOpenAiTagResponse = (value: unknown): value is OpenAiTagResponse =>
  typeof value === "object" && value !== null && "tags" in value;

const isOpenAiTagCandidate = (value: unknown): value is OpenAiTagCandidate => {
  if (typeof value !== "object" || value === null) {
    return false;
  }

  const candidate = value as Record<string, unknown>;

  return (
    typeof candidate.name === "string" &&
    typeof candidate.normalizedName === "string" &&
    Array.isArray(candidate.messageIds) &&
    candidate.messageIds.every((messageId) => typeof messageId === "string") &&
    typeof candidate.confidence === "number"
  );
};

const isAbortError = (error: unknown) =>
  error instanceof DOMException
    ? error.name === "AbortError"
    : error instanceof Error && error.name === "AbortError";
