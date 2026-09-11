import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { Project, ProjectInput } from '../types/resources';
import type { ProjectSummary } from '../types/operations';
export const projectsApi = {
  list: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Project>>({ url: '/projects', params, signal }),
  get: (id: string, signal?: AbortSignal) => request<Project>({ url: '/projects/' + id, signal }),
  summary: (id: string, signal?: AbortSignal) =>
    request<ProjectSummary>({ url: '/projects/' + id + '/summary', signal }),
  create: (data: ProjectInput) => request<Project>({ method: 'POST', url: '/projects', data }),
  update: (id: string, data: ProjectInput) =>
    request<Project>({ method: 'PUT', url: '/projects/' + id, data }),
  remove: (id: string) => request<null>({ method: 'DELETE', url: '/projects/' + id }),
};
