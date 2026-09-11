import { it, expect, vi } from 'vitest';
import { WebSocketClient } from '../features/realtime/WebSocketClient';
import { alert, pipelineId } from './fixtures';
it('uses exponential backoff and stops after ten failed attempts', async () => {
  vi.useFakeTimers();
  const ticket = vi.fn().mockRejectedValue(new Error('offline'));
  const state = vi.fn();
  const client = new WebSocketClient({
    url: 'ws://localhost',
    ticket,
    onState: state,
    onAlert: vi.fn(),
    onError: vi.fn(),
    random: () => 0.5,
  });
  client.start();
  await vi.advanceTimersByTimeAsync(0);
  expect(ticket).toHaveBeenCalledTimes(1);
  for (const [index, delay] of [
    1000, 2000, 4000, 8000, 16000, 30000, 30000, 30000, 30000,
  ].entries()) {
    await vi.advanceTimersByTimeAsync(delay - 1);
    expect(ticket).toHaveBeenCalledTimes(index + 1);
    await vi.advanceTimersByTimeAsync(1);
    expect(ticket).toHaveBeenCalledTimes(index + 2);
  }
  expect(state).toHaveBeenLastCalledWith('OFFLINE');
  await vi.advanceTimersByTimeAsync(120000);
  expect(ticket).toHaveBeenCalledTimes(10);
  client.stop();
});
it('subscribes once, validates alerts and reconnects with a fresh ticket', async () => {
  vi.useFakeTimers();
  const sockets: WebSocket[] = [];
  const sent: string[] = [];
  const ticket = vi.fn().mockResolvedValue({ ticket: 'x'.repeat(43) });
  const receive = vi.fn();
  const factory = () => {
    const socket = {
      readyState: 1,
      send: (s: string) => sent.push(s),
      close: vi.fn(),
      onopen: null,
      onmessage: null,
      onclose: null,
      onerror: null,
    } as unknown as WebSocket;
    sockets.push(socket);
    return socket;
  };
  const client = new WebSocketClient({
    url: 'ws://localhost',
    ticket,
    onState: vi.fn(),
    onAlert: receive,
    onError: vi.fn(),
    socket: factory,
    random: () => 0.5,
  });
  const stop = client.subscribe('PIPELINE', pipelineId);
  client.start();
  await vi.advanceTimersByTimeAsync(0);
  sockets[0].onopen?.call(sockets[0], new Event('open'));
  expect(JSON.parse(sent[0])).toEqual({ action: 'SUBSCRIBE', target: 'PIPELINE', id: pipelineId });
  sockets[0].onmessage?.call(
    sockets[0],
    new MessageEvent('message', { data: JSON.stringify({ type: 'ALERT', data: alert }) }),
  );
  expect(receive).toHaveBeenCalledWith(alert);
  sockets[0].onclose?.call(sockets[0], new CloseEvent('close'));
  await vi.advanceTimersByTimeAsync(1000);
  expect(ticket).toHaveBeenCalledTimes(2);
  sockets[1].onopen?.call(sockets[1], new Event('open'));
  expect(sent.filter((s) => s.includes('SUBSCRIBE'))).toHaveLength(2);
  stop();
  expect(sent.at(-1)).toContain('UNSUBSCRIBE');
  client.stop();
});
