import { request, refreshSession } from './axiosClient';
import type { Session, LoginInput, RegisterInput, User } from '../types/auth';
export const authApi = {
  login: (data: LoginInput) => request<Session>({ method: 'POST', url: '/auth/login', data }),
  register: (data: RegisterInput) =>
    request<Session>({ method: 'POST', url: '/auth/register', data }),
  me: () => request<User>({ url: '/auth/me' }),
  refresh: refreshSession,
  logout: () => request<null>({ method: 'POST', url: '/auth/logout' }),
  ticket: () =>
    request<{ ticket: string; expiresInSeconds: number }>({ method: 'POST', url: '/ws/ticket' }),
};
