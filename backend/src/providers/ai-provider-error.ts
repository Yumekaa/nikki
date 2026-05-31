export class AiProviderError extends Error {
  constructor(message = "AI provider request failed.") {
    super(message);
    this.name = "AiProviderError";
  }
}

export class AiTimeoutError extends Error {
  constructor(message = "AI provider request timed out.") {
    super(message);
    this.name = "AiTimeoutError";
  }
}

export const isAiProviderError = (error: unknown): error is AiProviderError =>
  error instanceof AiProviderError;

export const isAiTimeoutError = (error: unknown): error is AiTimeoutError =>
  error instanceof AiTimeoutError;
