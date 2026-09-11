import axios, { AxiosHeaders, type AxiosRequestConfig } from 'axios';
import { env } from '../config/env';
import { useAuthStore } from '../store/authStore';
import type { Envelope, ApiFailure } from '../types/api';
import type { Session } from '../types/auth';
export class ApiError extends Error {
  constructor(
    message: string,
    public status = 0,
    public correlationId: string | null = null,
    public fieldErrors: ApiFailure['fieldErrors'] = [],
  ) {
    super(message);
    this.name = 'ApiError';
  }
}
export function asApiError(error: unknown): ApiError {
  if (error instanceof ApiError) return error;
  if (axios.isAxiosError<ApiFailure>(error)) {
    const data = error.response?.data;
    const status = error.response?.status || 0;
    const message =
      status === 0
        ? 'Unable to connect to FlowSync. Check your connection and try again.'
        : status === 401
          ? 'Your session has expired. Please sign in again.'
          : status === 429
            ? 'Too many requests. Please wait a moment and try again.'
            : status >= 500
              ? 'FlowSync is temporarily unavailable. Please try again.'
              : data?.message || 'The request could not be completed.';
    return new ApiError(message, status, data?.correlationId || null, data?.fieldErrors);
  }
  return new ApiError('The request could not be completed. Please try again.');
}
export const http = axios.create({ baseURL: env.apiUrl, withCredentials: true, timeout: 15000 });
const refreshHttp = axios.create({ baseURL: env.apiUrl, withCredentials: true, timeout: 15000 });
let refreshing: Promise<Session> | null = null;
export function refreshSession(): Promise<Session> {
  if (!refreshing) {
    const generation = useAuthStore.getState().generation;
    refreshing = refreshHttp
      .post<Envelope<Session>>('/auth/refresh')
      .then((response) => {
        if (generation !== useAuthStore.getState().generation)
          throw new ApiError('Session ended.', 401);
        useAuthStore.getState().setSession(response.data.data);
        return response.data.data;
      })
      .catch((error) => {
        if (generation === useAuthStore.getState().generation) useAuthStore.getState().clear();
        throw asApiError(error);
      })
      .finally(() => {
        refreshing = null;
      });
  }
  return refreshing;
}
http.interceptors.request.use((config) => {
  const token = useAuthStore.getState().token;
  if (token && !/^\/auth\/(login|register)$/.test(config.url || ''))
    config.headers.set('Authorization', 'Bearer ' + token);
  return config;
});
http.interceptors.response.use(
  (response) => response,
  async (error: unknown) => {
    if (axios.isAxiosError(error) && error.response?.status === 401 && error.config) {
      const config = error.config as typeof error.config & { _retried?: boolean };
      if (!config._retried && !/^\/auth\/(login|register|refresh)$/.test(config.url || '')) {
        config._retried = true;
        const current = useAuthStore.getState().token;
        const session =
          current && config.headers.get('Authorization') !== 'Bearer ' + current
            ? { accessToken: current }
            : await refreshSession();
        config.headers = AxiosHeaders.from(config.headers);
        config.headers.set('Authorization', 'Bearer ' + session.accessToken);
        return http.request(config);
      }
    }
    throw asApiError(error);
  },
);
export async function request<T>(config: AxiosRequestConfig): Promise<T> {
  const response = await http.request<Envelope<T>>(config);
  if (!response.data.success) throw new ApiError('FlowSync could not complete the request.');
  return response.data.data;
}
