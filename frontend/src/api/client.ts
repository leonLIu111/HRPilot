/**
 * API Client (Axios 封装)。Phase 3
 *
 * 约定：
 * - baseURL: `/api/v1`（Vite proxy → http://localhost:8080）
 * - 请求拦截器：注入 traceId
 * - 响应拦截器：解包 R<T> 信封。code=0 → resolve(data)；code≠0 → reject(ApiError)
 * - HTTP 非 2xx：reject(ApiError)
 * - 超时 15s
 */

import axios, {
  AxiosError,
  type AxiosInstance,
  type AxiosRequestConfig,
  type InternalAxiosRequestConfig,
} from 'axios';
import { message } from 'antd';
import { ApiError, ApiErrorCode } from './types';
import type { ApiResponse } from './types';

const TRACE_ID_KEY = 'miaopin-trace-id';
export const AUTH_UNAUTHORIZED_EVENT = 'miaopin:unauthorized';

function genTraceId(): string {
  return Date.now().toString(36) + '-' + Math.random().toString(36).slice(2, 10);
}

const http: AxiosInstance = axios.create({
  baseURL: '/api/v1',
  timeout: 15000,
  withCredentials: true,
  withXSRFToken: true,
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN',
  headers: { 'Content-Type': 'application/json' },
});

http.interceptors.request.use((config: InternalAxiosRequestConfig) => {
  config.headers.set(TRACE_ID_KEY, genTraceId());
  return config;
});

http.interceptors.response.use(
  (response) => {
    const body = response.data as ApiResponse<unknown> | undefined;
    if (!body || typeof body !== 'object') {
      return response;
    }
    if (body.code === 0) {
      response.data = (body.data ?? null) as unknown;
      return response;
    }
    const err = new ApiError(body.message || 'business error', body.code, body.traceId, response.status);
    return Promise.reject(err);
  },
  (err: AxiosError<ApiResponse<unknown>>) => {
    if (err.response) {
      const body = err.response.data;
      const code = body?.code ?? err.response.status;
      const msg = body?.message ?? err.message ?? 'request failed';
      const apiErr = new ApiError(msg, code, body?.traceId, err.response.status);
      const requestUrl = err.config?.url ?? '';
      const isAuthRequest = requestUrl.includes('/auth/login') || requestUrl.includes('/auth/me');
      if (apiErr.code === ApiErrorCode.UNAUTHORIZED && !isAuthRequest) {
        window.dispatchEvent(new Event(AUTH_UNAUTHORIZED_EVENT));
      }
      if (!isAuthRequest && apiErr.code !== ApiErrorCode.NOT_FOUND) {
        message.error(msg);
      }
      return Promise.reject(apiErr);
    }
    const netErr = new ApiError(err.message || 'network error', 50001);
    message.error(netErr.message);
    return Promise.reject(netErr);
  },
);

export async function get<T>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const res = await http.get<T>(url, config);
  return res.data;
}

export async function post<T, B = unknown>(
  url: string,
  body?: B,
  config?: AxiosRequestConfig,
): Promise<T> {
  const res = await http.post<T>(url, body, config);
  return res.data;
}

export async function put<T, B = unknown>(
  url: string,
  body?: B,
  config?: AxiosRequestConfig,
): Promise<T> {
  const res = await http.put<T>(url, body, config);
  return res.data;
}

export async function patch<T, B = unknown>(
  url: string,
  body?: B,
  config?: AxiosRequestConfig,
): Promise<T> {
  const res = await http.patch<T>(url, body, config);
  return res.data;
}

export async function del<T = void>(url: string, config?: AxiosRequestConfig): Promise<T> {
  const res = await http.delete<T>(url, config);
  return res.data;
}

export { http };
export default http;
