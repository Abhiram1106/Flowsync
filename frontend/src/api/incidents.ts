import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { Incident } from '../types/operations';
export const incidentsApi = {
  list: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Incident>>({ url: '/incidents', params, signal }),
  get: (id: string, signal?: AbortSignal) => request<Incident>({ url: '/incidents/' + id, signal }),
  acknowledge: (id: string) =>
    request<Incident>({ method: 'POST', url: '/incidents/' + id + '/acknowledge' }),
  resolve: (id: string) =>
    request<Incident>({ method: 'POST', url: '/incidents/' + id + '/resolve' }),
  note: (id: string, body: string) =>
    request<Incident>({ method: 'POST', url: '/incidents/' + id + '/notes', data: { body } }),
};
