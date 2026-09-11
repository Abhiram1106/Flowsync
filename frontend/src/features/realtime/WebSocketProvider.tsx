import { createContext, useContext, useEffect, useMemo, type ReactNode } from 'react';
import { useQueryClient } from '@tanstack/react-query';
import { WebSocketClient } from './WebSocketClient';
import { applyAlert } from './alertCacheUpdates';
import { useAuthStore } from '../../store/authStore';
import { useWsStore } from '../../store/wsStore';
import { authApi } from '../../api/auth';
import { env } from '../../config/env';
import { useToast } from '../../components/common/ToastProvider';
const Context = createContext<WebSocketClient | null>(null);
export function WebSocketProvider({ children }: { children: ReactNode }) {
  const userId = useAuthStore((s) => s.user?.id);
  const query = useQueryClient();
  const toast = useToast();
  const client = useMemo(
    () =>
      new WebSocketClient({
        url: env.wsUrl,
        ticket: authApi.ticket,
        onState: (state) => {
          useWsStore.getState().setState(state);
          if (state === 'LIVE') void query.invalidateQueries();
        },
        onError: (message) => {
          useWsStore.getState().announce(message);
          toast(message, 'error');
        },
        onAlert: (event) => {
          applyAlert(query, event);
          useWsStore.getState().announce(event.message);
          let enabled = true;
          try {
            enabled = localStorage.getItem('flowsync.alertToasts') !== 'false';
          } catch {
            /* Preferences may be unavailable. */
          }
          if (enabled && event.severity !== 'INFO')
            toast(event.message, event.severity === 'CRITICAL' ? 'error' : 'info');
        },
      }),
    [query, toast],
  );
  useEffect(() => {
    if (!userId) return;
    let enabled = true;
    try {
      enabled = localStorage.getItem('flowsync.live') !== 'false';
    } catch {
      /* Preferences may be unavailable. */
    }
    if (enabled) client.start();
    const offline = () => client.stop();
    const online = () => {
      if (enabled) client.reconnect();
    };
    const preferences = () => {
      try {
        enabled = localStorage.getItem('flowsync.live') !== 'false';
      } catch {
        enabled = true;
      }
      if (enabled) client.reconnect();
      else client.stop();
    };
    window.addEventListener('offline', offline);
    window.addEventListener('online', online);
    window.addEventListener('beforeunload', offline);
    window.addEventListener('flowsync-preferences', preferences);
    return () => {
      client.stop();
      window.removeEventListener('offline', offline);
      window.removeEventListener('online', online);
      window.removeEventListener('beforeunload', offline);
      window.removeEventListener('flowsync-preferences', preferences);
    };
  }, [client, userId]);
  return <Context.Provider value={client}>{children}</Context.Provider>;
}
export const useSocketClient = () => useContext(Context);
