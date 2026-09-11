import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { Pipeline, PipelineInput, PipelineCreated, PipelineRotated } from '../types/resources';
import type { Analytics, Comparison, LatestStatus } from '../types/monitoring';
export const pipelinesApi = {
  list: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Pipeline>>({ url: '/pipelines', params, signal }),
  byProject: (id: string, params: Params = {}, signal?: AbortSignal) =>
    request<Page<Pipeline>>({ url: '/projects/' + id + '/pipelines', params, signal }),
  get: (id: string, signal?: AbortSignal) => request<Pipeline>({ url: '/pipelines/' + id, signal }),
  create: (id: string, data: PipelineInput) =>
    request<PipelineCreated>({ method: 'POST', url: '/projects/' + id + '/pipelines', data }),
  update: (id: string, data: PipelineInput) =>
    request<Pipeline>({ method: 'PUT', url: '/pipelines/' + id, data }),
  remove: (id: string) => request<null>({ method: 'DELETE', url: '/pipelines/' + id }),
  rotate: (id: string) =>
    request<PipelineRotated>({ method: 'POST', url: '/pipelines/' + id + '/rotate-secret' }),
  latest: (id: string, signal?: AbortSignal) =>
    request<LatestStatus>({ url: '/pipelines/' + id + '/latest-status', signal }),
  analytics: (id: string, signal?: AbortSignal) =>
    request<Analytics>({ url: '/pipelines/' + id + '/analytics', signal }),
  compare: (ids: string[], signal?: AbortSignal) =>
    request<Comparison[]>({ url: '/pipelines/compare', params: { ids: ids.join(',') }, signal }),
};
