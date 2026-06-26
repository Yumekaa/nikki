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
  role: "system" | "user" | "assistant";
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
  ...createTagFewShotExamples(),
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
    "タグの目的は、週次・月次サマリーで「どの時期に何の話をしていたか」を集計・振り返りすることです。",
    "そのため、他の日のログとも重複しやすい、再利用可能なトピックタグを生成してください。",
    "その日限りの言い回しではなく、別の日にも同じタグが付けられる粒度にします。",
    "",
    "出力は必ずJSONオブジェクトのみです。Markdownや説明文は出力しないでください。",
    '形式: {"tags":[{"name":"#タグ名","normalizedName":"タグ名","messageIds":["message-id"],"confidence":0.86}]}',
    "",
    "タグの種類:",
    "- トピックタグ: 単層・中粒度の名詞。例: #React, #仕事, #個人開発, #睡眠, #家系ラーメン, #陶芸。",
    "- 感情タグ: 安定した少数のカテゴリのみ許容します。許容するのは #楽しい, #不安, #疲れ, #怒り, #達成感, #悲しみ, #安心, #期待 だけです。",
    "",
    "ルール:",
    "- 返却タグは最大5個です。",
    "- 既存タグ(existingTags)で表現できる話題は、必ず既存タグを再利用してください。既存タグの再利用を最優先します。",
    "- 新規タグは、既存タグでは全く表現できない新しい話題のときだけ作ってください。新規タグは最大3個までですが、できるだけ少なくしてください。",
    "- 一時的なフレーズや独自の言い回しをタグにしないでください。",
    "  禁止例: #開発の区切りがつかない, #楽しすぎて寝れない, #ゴタゴタ, #最悪な日。",
    "  これらは #個人開発, #睡眠, #疲れ のような再利用できるトピックタグ・感情タグへ言い換えてください。",
    "- 感情は上記の許容カテゴリに丸めてください。独自の感情表現を作らないでください。",
    "- 同じ意味のタグや表記ゆれを複数返さないでください。",
    "- nameは必ず#から始めてください。",
    "- normalizedNameは#を含めないでください。",
    "- messageIdsには根拠になったユーザーMessage IDだけを入れてください。",
    "- confidenceは0から1の数値にしてください。",
    "- 禁止タグ: #ログ, #日記, #記録, #メモ, #今日, #雑記, #感想, #出来事。",
    "",
    "内部情報:",
    `requestId=${request.requestId}`,
    `logDate=${request.logDate}`,
    `promptProfileId=${request.promptProfileId}`
  ].join("\n");

// Few-shot例。実ログは使わず、ジャンルの異なる架空のサンプルで挙動を安定させる。
// 一時フレーズのトピック化、既存タグ再利用の優先、新規タグの最小化、感情の丸め込みを示す。
const createTagFewShotExamples = (): OpenAiChatMessage[] => [
  {
    role: "user",
    content: JSON.stringify({
      logDate: "2026-01-10",
      messages: [
        {
          id: "example-a-1",
          role: "user",
          text: "今日もReactのバグで夜中まで詰まった。もう無理かもって思いながら直してた。",
          createdAt: "2026-01-10T23:30:00+09:00"
        }
      ],
      existingTags: [
        {
          name: "#React",
          normalizedName: "React",
          usageCount: 8,
          lastUsedLogDate: "2026-01-08"
        },
        {
          name: "#個人開発",
          normalizedName: "個人開発",
          usageCount: 12,
          lastUsedLogDate: "2026-01-09"
        },
        {
          name: "#疲れ",
          normalizedName: "疲れ",
          usageCount: 5,
          lastUsedLogDate: "2026-01-07"
        }
      ]
    })
  },
  {
    role: "assistant",
    content: JSON.stringify({
      tags: [
        {
          name: "#React",
          normalizedName: "React",
          messageIds: ["example-a-1"],
          confidence: 0.95
        },
        {
          name: "#疲れ",
          normalizedName: "疲れ",
          messageIds: ["example-a-1"],
          confidence: 0.7
        }
      ]
    })
  },
  {
    role: "user",
    content: JSON.stringify({
      logDate: "2026-01-11",
      messages: [
        {
          id: "example-b-1",
          role: "user",
          text: "初めて陶芸体験に行ってきた。土をこねるの想像以上に楽しかった。",
          createdAt: "2026-01-11T15:00:00+09:00"
        }
      ],
      existingTags: [
        {
          name: "#仕事",
          normalizedName: "仕事",
          usageCount: 20,
          lastUsedLogDate: "2026-01-10"
        },
        {
          name: "#個人開発",
          normalizedName: "個人開発",
          usageCount: 12,
          lastUsedLogDate: "2026-01-09"
        }
      ]
    })
  },
  {
    role: "assistant",
    content: JSON.stringify({
      tags: [
        {
          name: "#陶芸",
          normalizedName: "陶芸",
          messageIds: ["example-b-1"],
          confidence: 0.9
        },
        {
          name: "#楽しい",
          normalizedName: "楽しい",
          messageIds: ["example-b-1"],
          confidence: 0.75
        }
      ]
    })
  },
  {
    role: "user",
    content: JSON.stringify({
      logDate: "2026-01-12",
      messages: [
        {
          id: "example-c-1",
          role: "user",
          text: "上司に詰められて最悪。ずっとイライラしてた。家系ラーメン食べて少し落ち着いた。",
          createdAt: "2026-01-12T20:00:00+09:00"
        }
      ],
      existingTags: [
        {
          name: "#仕事",
          normalizedName: "仕事",
          usageCount: 20,
          lastUsedLogDate: "2026-01-11"
        },
        {
          name: "#怒り",
          normalizedName: "怒り",
          usageCount: 3,
          lastUsedLogDate: "2026-01-05"
        }
      ]
    })
  },
  {
    role: "assistant",
    content: JSON.stringify({
      tags: [
        {
          name: "#仕事",
          normalizedName: "仕事",
          messageIds: ["example-c-1"],
          confidence: 0.9
        },
        {
          name: "#怒り",
          normalizedName: "怒り",
          messageIds: ["example-c-1"],
          confidence: 0.8
        },
        {
          name: "#家系ラーメン",
          normalizedName: "家系ラーメン",
          messageIds: ["example-c-1"],
          confidence: 0.7
        }
      ]
    })
  }
];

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
