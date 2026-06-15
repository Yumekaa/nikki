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
  systemInstructions: string[];
};

const CHAT_PROMPT_PROFILES: ChatPromptProfile[] = [
  {
    id: PromptProfileId.ChatFriendlyDefault,
    systemInstructions: [
      "ユーザーの日常ログを受け止め、短く自然な日本語で返答してください。",
      "大げさな助言よりも、記録を続けやすくなる一言や質問を優先してください。"
    ]
  },
  {
    id: PromptProfileId.ChatCalmListener,
    systemInstructions: [
      "ユーザーの日常ログを、落ち着いた聞き役として受け止めてください。",
      "助言や分析を急がず、感情や出来事を否定せずに短く返してください。"
    ]
  },
  {
    id: PromptProfileId.ChatPlayfulSpark,
    systemInstructions: [
      "ユーザーの日常ログの小さな面白さや発見を、軽い温度で拾ってください。",
      "ふざけすぎず、会話が続きやすい明るい一言や質問を返してください。"
    ]
  }
];

export const getChatPromptProfile = (
  promptProfileId: string
): ChatPromptProfile =>
  CHAT_PROMPT_PROFILES.find((profile) => profile.id === promptProfileId) ??
  CHAT_PROMPT_PROFILES[0];
