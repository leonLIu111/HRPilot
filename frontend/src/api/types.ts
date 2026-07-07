/** API 通用类型。Phase 3 */

export interface ApiResponse<T> {
  code: number;
  message: string;
  data: T | null;
  traceId?: string;
}

export interface PageResponse<T> {
  list: T[];
  total: number;
  page: number;
  pageSize: number;
  pageNum?: number;
  pages?: number;
}

export const ApiErrorCode = {
  SUCCESS: 0,
  BAD_REQUEST: 10001,
  VALIDATION_FAILED: 10002,
  MISSING_PARAMETER: 10003,
  TYPE_MISMATCH: 10004,
  BODY_NOT_READABLE: 10005,
  NOT_FOUND: 20001,
  ALREADY_EXISTS: 20002,
  BIZ_ERROR: 30001,
  FORBIDDEN: 40001,
  UNAUTHORIZED: 40002,
  INTERNAL_ERROR: 50001,
} as const;

export type ApiErrorCodeType = (typeof ApiErrorCode)[keyof typeof ApiErrorCode];

export class ApiError extends Error {
  readonly code: number;
  readonly traceId?: string;
  readonly httpStatus?: number;

  constructor(message: string, code: number, traceId?: string, httpStatus?: number) {
    super(message);
    this.name = 'ApiError';
    this.code = code;
    this.traceId = traceId;
    this.httpStatus = httpStatus;
  }

  get isBizError(): boolean {
    return this.code >= 10001 && this.code < 50000;
  }
}