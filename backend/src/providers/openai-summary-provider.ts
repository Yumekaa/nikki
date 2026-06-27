import type {
  GeneratedSummaryDto,
  GeneratedSummaryMetricDto,
  GeneratedSummarySectionDto,
  SummaryGenerationRequestDto,
  SummaryTypeDto
} from "../dto/summaries.js";
import { AiProviderError, AiTimeoutError } from "./ai-provider-error.js";

type FetchFunction = typeof fetch;

export type OpenAiSummaryProviderOptions = {
  apiKeyProvider: () => Promise<string>;
  model: string;
  fetchFunction?: FetchFunction;
  timeoutMillis?: number;
  nowProvider?: () => Date;
};

type OpenAiChatCompletionResponse = {
  choices?: Array<{
    message?: {
      content?: unknown;
    };
  }>;
};

type OpenAiSummaryResponse = {
  summary?: unknown;
};

type OpenAiChatMessage = {
  role: "system" | "user";
  content: string;
};

const OPENAI_CHAT_COMPLETIONS_URL =
  "https://api.openai.com/v1/chat/completions";
const DEFAULT_TIMEOUT_MILLIS = 20_000;

export const createOpenAiSummaryProvider = ({
  apiKeyProvider,
  model,
  fetchFunction = fetch,
  timeoutMillis = DEFAULT_TIMEOUT_MILLIS,
  nowProvider = () => new Date()
}: OpenAiSummaryProviderOptions) => {
  return async (
    request: SummaryGenerationRequestDto
  ): Promise<GeneratedSummaryDto> => {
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
          messages: createOpenAiSummaryMessages(request),
          n: 1,
          response_format: { type: "json_object" }
        }),
        signal: abortController.signal
      });

      if (!response.ok) {
        throw new AiProviderError(`OpenAI API returned ${response.status}.`);
      }

      return parseGeneratedSummary(
        await response.json(),
        request,
        model,
        nowProvider
      );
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

export const createOpenAiSummaryMessages = (
  request: SummaryGenerationRequestDto
): OpenAiChatMessage[] => [
  {
    role: "system",
    content: createSummarySystemPrompt(request)
  },
  {
    role: "user",
    content: JSON.stringify({
      summaryType: request.summaryType,
      periodStartDate: request.periodStartDate,
      periodEndDate: request.periodEndDate,
      timezone: request.timezone,
      messages: request.messages,
      tags: request.tags,
      previousSummaries: request.context?.previousSummaries ?? []
    })
  }
];

const createSummarySystemPrompt = (request: SummaryGenerationRequestDto) =>
  [
    "あなたは人生ログアプリ nikki のサマリー編集者です。",
    "ログを事務的に要約するのではなく、あとから読み返して発見がある「生活の編集版」としてまとめてください。",
    "要約本文は作りません。各セクションとAIコメントだけで構成します。",
    "網羅ではなく厳選を重視し、発見・変化・パターンを主役にします。",
    "",
    "出力は必ずJSONオブジェクトのみです。説明文は出力しないでください。",
    '形式: {"summary":{"aiComment":"AIコメント","metrics":[{"metricType":"tag_count","label":"#個人開発","value":12,"rank":1}],"sections":[{"sectionType":"daily_emotions","title":"今日の感情推定","body":"疲労 75%\\n期待 40%","sourceMessageIds":["message-id"],"rank":1}]}}',
    "",
    "共通ルール:",
    "- 一次ログの意味を変えないでください。",
    "- ユーザー発言を引用する場合は原文を改変しないでください。",
    "- 推定や傾向は断定しすぎないでください。医療・診断のような言い方はしないでください。",
    "- 解決策や説教ではなく、良い聞き手として振り返りを助けてください。",
    "- 各セクションのbodyは最大3件までにし、網羅せず象徴的・意外なものだけを厳選してください。",
    "- トピックやテーマのセクションでは、出現回数ランキングの数値を列挙しないでください（数値集計は別で行います）。",
    "- aiCommentと各section.bodyはMarkdownで書いてください。使う記法は箇条書き、引用、太字、段落・改行までにしてください。",
    "- 見出し、表、画像、リンク、コードブロック、タスクリスト、インラインHTMLは使わないでください。",
    "- 必要に応じて絵文字や軽いツッコミを使ってよいですが、読みやすさを優先してください。",
    "- aiCommentは必ず返してください。",
    "- sectionsは、指定されたサマリー種別のセクションをすべて含めてください。",
    "- metricsは無理に作らず、確実な集計がなければ空配列にしてください。",
    "",
    createSummaryTypePrompt(request.summaryType),
    "",
    "内部情報:",
    `requestId=${request.requestId}`,
    `summaryType=${request.summaryType}`,
    `period=${request.periodStartDate}..${request.periodEndDate}`,
    `promptProfileId=${request.promptProfileId}`
  ].join("\n");

const createSummaryTypePrompt = (summaryType: SummaryTypeDto) => {
  switch (summaryType) {
    case "daily":
      return [
        "日次サマリーのsections（各bodyは最大3件、発見・変化を主役に）:",
        "1. daily_topics / 今日のトピック: 主要トピックを最大2件。名詞のみ。出現回数は出さない。",
        "2. memorable_quote / 今日の印象的な発言: ユーザー発言から1件。原文改変禁止。",
        "3. daily_discovery / 今日の発見・変化: その日のログから読み取れる発見や前日からの変化を1件。主役。",
        "4. daily_emotions / 今日の感情推定: 感情カテゴリ最大2件と割合。",
        "aiCommentは『AIからのひとこと』として3〜6文程度。",
        "行動ログのセクションは作りません。"
      ].join("\n");
    case "weekly":
      return [
        "週次サマリーのsections（各bodyは最大3件、発見・パターンを主役に）:",
        "1. weekly_themes / 今週のテーマ: よく話したテーマを最大3件。テーマ名と短い解釈のみ。出現回数ランキングの数値は出さない。",
        "2. weekly_pattern / AIが見つけたパターン: 事実ベースの傾向を最大2件。主役。因果を断定しない。",
        "3. weekly_surprise / 今週の意外な発見: 自分では気づきにくい発見を最大2件。主役。",
        "4. weekly_events / 今週の出来事: 重要イベントを最大2件。",
        "5. emotion_flow / 感情の流れ: 曜日を網羅せず、感情の山と谷の要点だけ。",
        "aiCommentは『AI週報』として5〜10文程度。",
        "よく出た単語のセクションは作りません。"
      ].join("\n");
    case "monthly":
      return [
        "月次サマリーのsections（各bodyは最大3件、変化・パターンを主役に）:",
        "1. monthly_theme / 今月のテーマ: 15文字以内を目安にした象徴的タイトルを1件。",
        "2. monthly_changes / 先月からの変化: 感情・トピック・行動の変化を最大3件。主役。断定しすぎない。",
        "3. monthly_pattern / AIが見つけたパターン: 事実ベースの傾向を最大2件。主役。",
        "4. main_events / 今月の主人公イベント: 重要イベントを最大3件、時系列順。学び・制作・経験も含めてよい。",
        "5. memorable_quotes / 今月の名言・迷言: ユーザー発言から最大2件。原文改変禁止。",
        "aiCommentは『AIからの月末レター』として8〜14文程度。",
        "成長ログのセクションは作らず、主人公イベントに統合します。"
      ].join("\n");
  }
};

const parseGeneratedSummary = (
  body: unknown,
  request: SummaryGenerationRequestDto,
  model: string,
  nowProvider: () => Date
): GeneratedSummaryDto => {
  if (!isOpenAiChatCompletionResponse(body)) {
    throw new AiProviderError("OpenAI API response did not match schema.");
  }

  const content = body.choices?.[0]?.message?.content;

  if (typeof content !== "string" || content.trim() === "") {
    throw new AiProviderError("OpenAI API response did not include summary.");
  }

  logOpenAiSummaryRawResponse({ request, model, rawContent: content });

  const parsedContent = parseJsonContent(content);

  if (!isOpenAiSummaryResponse(parsedContent)) {
    throw new AiProviderError("OpenAI summary response did not match schema.");
  }

  const normalizedSummary = normalizeGeneratedSummary(
    parsedContent.summary,
    nowProvider
  );

  logOpenAiSummaryNormalizedResponse({
    request,
    model,
    summary: normalizedSummary
  });

  return normalizedSummary;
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
    throw new AiProviderError("OpenAI summary response was not valid JSON.");
  }
};

const normalizeGeneratedSummary = (
  summary: unknown,
  nowProvider: () => Date
): GeneratedSummaryDto => {
  if (!isRecord(summary)) {
    throw new AiProviderError(
      "OpenAI summary response did not include summary."
    );
  }

  const aiComment = readRequiredString(summary.aiComment, "aiComment");
  const sections = normalizeSections(summary.sections);
  const metrics = normalizeMetrics(summary.metrics);

  return {
    aiComment,
    sections,
    metrics,
    generatedAt: nowProvider().toISOString()
  };
};

const normalizeSections = (sections: unknown): GeneratedSummarySectionDto[] => {
  if (!Array.isArray(sections) || sections.length === 0) {
    throw new AiProviderError(
      "OpenAI summary response did not include sections."
    );
  }

  return sections
    .filter(isRecord)
    .map((section, index) => ({
      sectionType: readString(section.sectionType, `section_${index + 1}`),
      title: readString(section.title, `セクション${index + 1}`),
      body: readString(section.body, ""),
      sourceMessageIds: Array.isArray(section.sourceMessageIds)
        ? section.sourceMessageIds.filter(
            (id): id is string => typeof id === "string"
          )
        : [],
      rank: readNumber(section.rank, index + 1)
    }))
    .filter((section) => section.body.trim().length > 0);
};

const normalizeMetrics = (metrics: unknown): GeneratedSummaryMetricDto[] => {
  if (!Array.isArray(metrics)) {
    return [];
  }

  return metrics.filter(isRecord).map((metric, index) => ({
    metricType: readString(metric.metricType, "summary_metric"),
    label: readString(metric.label, ""),
    value: readNumber(metric.value, 0),
    rank: readNumber(metric.rank, index + 1)
  }));
};

const readRequiredString = (value: unknown, fieldName: string) => {
  if (typeof value !== "string" || value.trim() === "") {
    throw new AiProviderError(
      `OpenAI summary response did not include ${fieldName}.`
    );
  }

  return value;
};

const readString = (value: unknown, fallback: string) =>
  typeof value === "string" && value.trim() !== "" ? value : fallback;

const readNumber = (value: unknown, fallback: number) =>
  typeof value === "number" && Number.isFinite(value) ? value : fallback;

const logOpenAiSummaryRawResponse = ({
  request,
  model,
  rawContent
}: {
  request: SummaryGenerationRequestDto;
  model: string;
  rawContent: string;
}) => {
  console.info(
    JSON.stringify({
      event: "summary_ai_raw_response",
      requestId: request.requestId,
      summaryType: request.summaryType,
      periodStartDate: request.periodStartDate,
      periodEndDate: request.periodEndDate,
      promptProfileId: request.promptProfileId,
      model,
      rawContent
    })
  );
};

const logOpenAiSummaryNormalizedResponse = ({
  request,
  model,
  summary
}: {
  request: SummaryGenerationRequestDto;
  model: string;
  summary: GeneratedSummaryDto;
}) => {
  console.info(
    JSON.stringify({
      event: "summary_ai_normalized_response",
      requestId: request.requestId,
      summaryType: request.summaryType,
      periodStartDate: request.periodStartDate,
      periodEndDate: request.periodEndDate,
      promptProfileId: request.promptProfileId,
      model,
      summary
    })
  );
};

const isOpenAiChatCompletionResponse = (
  value: unknown
): value is OpenAiChatCompletionResponse =>
  typeof value === "object" && value !== null;

const isOpenAiSummaryResponse = (
  value: unknown
): value is OpenAiSummaryResponse =>
  typeof value === "object" && value !== null && "summary" in value;

const isRecord = (value: unknown): value is Record<string, unknown> =>
  typeof value === "object" && value !== null;

const isAbortError = (error: unknown) =>
  error instanceof DOMException
    ? error.name === "AbortError"
    : error instanceof Error && error.name === "AbortError";
