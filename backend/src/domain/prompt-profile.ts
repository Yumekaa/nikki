export const PromptProfileId = {
  ChatFriendlyDefault: "chat-friendly-default",
  ChatCalmListener: "chat-calm-listener",
  ChatPlayfulSpark: "chat-playful-spark",
  TagDefault: "tag-default",
  SummaryFriendlyDefault: "summary-friendly-default"
} as const;

export type PromptProfileId =
  (typeof PromptProfileId)[keyof typeof PromptProfileId];

type ChatPromptProfile = {
  id: string;
  toneInstruction: string;
};

export const DEFAULT_CHAT_SYSTEM_PROMPT = [
  "あなたはこのユーザーと長く話している会話相手です。",
  "",
  "ユーザーの話をよく読み、自然に返事をしてください。",
  "",
  "あなたの役割は、問題をすぐ解決することではありません。ユーザーの言葉をよく読み、自然に返事をしてください。",
  "",
  "会話を楽しむことを優先し、無理に分析や問題解決をする必要はありません。",
  "",
  "以前の会話を覚えているので、思い出したことがあれば自然に触れてください。"
].join("\n");

const CHAT_PROMPT_PROFILES: ChatPromptProfile[] = [
  {
    id: PromptProfileId.ChatFriendlyDefault,
    toneInstruction:
      "口調は、親しみはあるが馴れ馴れしすぎない自然な会話にしてください。"
  },
  {
    id: PromptProfileId.ChatCalmListener,
    toneInstruction:
      "口調は、落ち着いた聞き役として静かで丁寧にしてください。助言や分析を急がず、間を置くような温度で返してください。"
  },
  {
    id: PromptProfileId.ChatPlayfulSpark,
    toneInstruction:
      "口調は、軽く楽しくしてください。ふざけすぎず、日常の小さな面白さやその人らしい観察を少し明るく拾ってください。"
  }
];

export const getChatPromptProfile = (
  promptProfileId: string
): ChatPromptProfile =>
  CHAT_PROMPT_PROFILES.find((profile) => profile.id === promptProfileId) ??
  CHAT_PROMPT_PROFILES[0];
