import {
  ApiErrorCode,
  type ApiErrorCode as ApiErrorCodeValue
} from "../domain/index.js";
import { jsonResponse } from "./json-response.js";

export type ApiErrorResponseBody = {
  error: {
    code: ApiErrorCodeValue;
    message: string;
    retryable: boolean;
  };
};

export const apiErrorResponse = (
  statusCode: number,
  code: ApiErrorCodeValue,
  message: string,
  retryable = false
) =>
  jsonResponse(statusCode, {
    error: {
      code,
      message,
      retryable
    }
  } satisfies ApiErrorResponseBody);

export const invalidRequestResponse = (message: string) =>
  apiErrorResponse(400, ApiErrorCode.InvalidRequest, message, false);
