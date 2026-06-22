const readRequestTimeoutMillis = () => {
  const rawValue = process.env.OPENAI_REQUEST_TIMEOUT_MILLIS;
  const parsedValue = rawValue == null ? NaN : Number(rawValue);

  return Number.isFinite(parsedValue) && parsedValue > 0
    ? parsedValue
    : 12_000;
};

export const openAiConfig = {
  apiKeyParameterName:
    process.env.OPENAI_API_KEY_PARAMETER_NAME ?? "/nikki/dev/openai/api-key",
  model: process.env.OPENAI_MODEL ?? "gpt-5.2",
  requestTimeoutMillis: readRequestTimeoutMillis()
} as const;
