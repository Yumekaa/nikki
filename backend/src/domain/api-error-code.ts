export const ApiErrorCode = {
  AiTimeout: "AI_TIMEOUT",
  AiProviderError: "AI_PROVIDER_ERROR",
  InvalidRequest: "INVALID_REQUEST",
  InternalError: "INTERNAL_ERROR"
} as const;

export type ApiErrorCode = (typeof ApiErrorCode)[keyof typeof ApiErrorCode];
