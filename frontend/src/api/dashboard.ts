import { request } from './axiosClient';
import type { Dashboard, EnvironmentSummary, FailureBucket, Activity } from '../types/operations';
export const dashboardApi = {
  summary: (signal?: AbortSignal) => request<Dashboard>({ url: '/dashboard/summary', signal }),
  trend: (days = 14, signal?: AbortSignal) =>
    request<FailureBucket[]>({ url: '/dashboard/failure-trend', params: { days }, signal }),
  activity: (limit = 20, signal?: AbortSignal) =>
    request<Activity[]>({ url: '/dashboard/activity', params: { limit }, signal }),
  environments: (signal?: AbortSignal) =>
    request<EnvironmentSummary[]>({ url: '/environments', signal }),
};
