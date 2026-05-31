export const openAiConfig = {
  apiKeyParameterName:
    process.env.OPENAI_API_KEY_PARAMETER_NAME ?? "/nikki/dev/openai/api-key",
  model: process.env.OPENAI_MODEL ?? "gpt-5.4-mini",
  requestTimeoutMillis: 12_000
} as const;
