import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { Run, RunLog } from '../types/monitoring';
export const runsApi = {
  list: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Run>>({ url: '/runs', params, signal }),
  get: (pipelineId: string, id: string, signal?: AbortSignal) =>
    request<Run>({ url: '/pipelines/' + pipelineId + '/runs/' + id, signal }),
  logs: (id: string, params: Params = {}, signal?: AbortSignal) =>
    request<Page<RunLog>>({ url: '/runs/' + id + '/logs', params, signal }),
};
