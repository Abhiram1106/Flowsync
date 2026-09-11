import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { User, Role } from '../types/auth';
import type { Delivery, AuditLog, SystemHealth, SearchResults } from '../types/operations';
export const operationsApi = {
  deliveries: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Delivery>>({ url: '/webhooks/deliveries', params, signal }),
  delivery: (id: string, signal?: AbortSignal) =>
    request<Delivery>({ url: '/webhooks/deliveries/' + id, signal }),
  audit: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<AuditLog>>({ url: '/audit-logs', params, signal }),
  users: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<User>>({ url: '/admin/users', params, signal }),
  role: (id: string, role: Role) =>
    request<User>({ method: 'PATCH', url: '/admin/users/' + id + '/role', data: { role } }),
  status: (id: string, enabled: boolean) =>
    request<User>({ method: 'PATCH', url: '/admin/users/' + id + '/status', data: { enabled } }),
  health: (signal?: AbortSignal) => request<SystemHealth>({ url: '/admin/system-health', signal }),
  search: (q: string, signal?: AbortSignal) =>
    request<SearchResults>({ url: '/search', params: { q }, signal }),
};
