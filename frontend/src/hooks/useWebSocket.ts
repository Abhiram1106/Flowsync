import { useEffect } from 'react';
import { useSocketClient } from '../features/realtime/WebSocketProvider';
import type { Target } from '../features/realtime/WebSocketClient';
export function useWebSocket(target: Target, id: string, enabled = true) {
  const client = useSocketClient();
  useEffect(() => {
    if (enabled) return client?.subscribe(target, id);
  }, [client, target, id, enabled]);
  return client;
}
