import { request } from './axiosClient';
import type { Page, Params } from '../types/api';
import type { Notification } from '../types/operations';
export const notificationsApi = {
  list: (params: Params = {}, signal?: AbortSignal) =>
    request<Page<Notification>>({ url: '/notifications', params, signal }),
  unread: (signal?: AbortSignal) =>
    request<{ count: number }>({ url: '/notifications/unread-count', signal }),
  read: (id: string) =>
    request<Notification>({ method: 'PATCH', url: '/notifications/' + id + '/read' }),
  readAll: () => request<null>({ method: 'POST', url: '/notifications/read-all' }),
};
