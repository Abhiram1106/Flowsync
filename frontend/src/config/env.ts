import { z } from 'zod';
const absolute = z.string().url();
const origin = window.location.origin;
const rawApi = import.meta.env.VITE_API_BASE_URL || origin + '/api';
const rawWs = import.meta.env.VITE_WS_URL || origin.replace(/^http/, 'ws');
export const env = {
  apiUrl: absolute.parse(new URL(rawApi, origin).href).replace(/\/$/, ''),
  wsUrl: absolute.parse(rawWs).replace(/\/$/, ''),
  repositoryUrl: import.meta.env.VITE_REPOSITORY_URL
    ? absolute.parse(import.meta.env.VITE_REPOSITORY_URL)
    : null,
};
if (!/^https?:/.test(env.apiUrl) || !/^wss?:/.test(env.wsUrl))
  throw new Error('Invalid FlowSync server configuration.');
if (import.meta.env.PROD && (!env.apiUrl.startsWith('https:') || !env.wsUrl.startsWith('wss:')))
  throw new Error('Production FlowSync requires HTTPS and WSS.');
if (env.repositoryUrl && !env.repositoryUrl.startsWith('https:'))
  throw new Error('Repository link must use HTTPS.');
