import { z } from 'zod';
import { STATUSES, ENVIRONMENTS } from '../../config/constants';
import type { AlertEvent } from '../../types/monitoring';
import type { ConnectionState } from '../../store/wsStore';
export const alertSchema = z.object({
  eventType: z.string().min(1).max(100),
  projectId: z.string().regex(/^[a-f0-9]{24}$/i),
  pipelineId: z.string().regex(/^[a-f0-9]{24}$/i),
  pipelineName: z.string().max(100),
  runId: z.string().regex(/^[a-f0-9]{24}$/i),
  status: z.enum(STATUSES),
  branch: z.string().nullable(),
  commitSha: z.string().nullable(),
  environment: z.enum(ENVIRONMENTS),
  durationSeconds: z.number().nonnegative().nullable(),
  severity: z.enum(['INFO', 'WARNING', 'CRITICAL']),
  message: z.string().max(4000),
  createdAt: z.string().datetime(),
});
export type Target = 'PROJECT' | 'PIPELINE';
interface Options {
  url: string;
  ticket: () => Promise<{ ticket: string }>;
  onState: (state: ConnectionState) => void;
  onAlert: (event: AlertEvent) => void;
  onError: (message: string) => void;
  socket?: (url: string) => WebSocket;
  random?: () => number;
}
export class WebSocketClient {
  private socket: WebSocket | null = null;
  private timer: ReturnType<typeof setTimeout> | null = null;
  private stable: ReturnType<typeof setTimeout> | null = null;
  private heartbeat: ReturnType<typeof setInterval> | null = null;
  private failures = 0;
  private stopped = true;
  private epoch = 0;
  private subscriptions = new Map<string, number>();
  private lastFrame = 0;
  private seen = new Set<string>();
  constructor(private options: Options) {}
  start() {
    if (!this.stopped) return;
    this.stopped = false;
    this.failures = 0;
    void this.connect();
  }
  stop() {
    this.stopped = true;
    this.epoch++;
    this.clearTimers();
    const socket = this.socket;
    this.socket = null;
    socket?.close(1000, 'Session closed');
    this.options.onState('OFFLINE');
  }
  reconnect() {
    this.stop();
    this.start();
  }
  private clearTimers() {
    if (this.timer) clearTimeout(this.timer);
    if (this.stable) clearTimeout(this.stable);
    if (this.heartbeat) clearInterval(this.heartbeat);
    this.timer = this.stable = this.heartbeat = null;
  }
  subscribe(target: Target, id: string) {
    if (!/^[a-f0-9]{24}$/i.test(id)) return () => undefined;
    const key = target + ':' + id;
    const count = this.subscriptions.get(key) || 0;
    if (!count && this.subscriptions.size >= 20) {
      this.options.onError('Live subscription limit reached. Close another monitored view first.');
      return () => undefined;
    }
    this.subscriptions.set(key, count + 1);
    if (!count) this.send({ action: 'SUBSCRIBE', target, id });
    return () => {
      const next = (this.subscriptions.get(key) || 1) - 1;
      if (next <= 0) {
        this.subscriptions.delete(key);
        this.send({ action: 'UNSUBSCRIBE', target, id });
      } else this.subscriptions.set(key, next);
    };
  }
  private send(value: object) {
    if (this.socket?.readyState === 1) this.socket.send(JSON.stringify(value));
  }
  private async connect() {
    const epoch = ++this.epoch;
    this.options.onState(this.failures ? 'RECONNECTING' : 'CONNECTING');
    try {
      const { ticket } = await this.options.ticket();
      if (this.stopped || epoch !== this.epoch) return;
      if (!/^[A-Za-z0-9_-]{43}$/.test(ticket)) throw new Error('Invalid ticket');
      const socket = (this.options.socket || ((url) => new WebSocket(url)))(
        this.options.url + '/ws/alerts?ticket=' + encodeURIComponent(ticket),
      );
      this.socket = socket;
      this.timer = setTimeout(() => socket.close(1000, 'Connection timeout'), 15000);
      socket.onopen = () => {
        if (this.stopped || epoch !== this.epoch) {
          socket.close();
          return;
        }
        if (this.timer) clearTimeout(this.timer);
        this.timer = null;
        this.lastFrame = Date.now();
        this.options.onState('LIVE');
        this.stable = setTimeout(() => {
          this.failures = 0;
        }, 10000);
        for (const key of this.subscriptions.keys()) {
          const [target, id] = key.split(':');
          this.send({ action: 'SUBSCRIBE', target, id });
        }
        this.heartbeat = setInterval(() => {
          if (Date.now() - this.lastFrame > 60000) socket.close(1000, 'Heartbeat timeout');
          else this.send({ action: 'PING' });
        }, 25000);
      };
      socket.onmessage = (message) => {
        if (this.stopped || epoch !== this.epoch || this.socket !== socket) return;
        if (typeof message.data !== 'string' || message.data.length > 65536) return;
        try {
          const parsed: unknown = JSON.parse(message.data);
          const envelope = z
            .object({
              type: z.string(),
              data: z.unknown().optional(),
              message: z.string().nullable().optional(),
            })
            .safeParse(parsed);
          if (!envelope.success) return;
          this.lastFrame = Date.now();
          if (envelope.data.type === 'ALERT') {
            const alert = alertSchema.safeParse(envelope.data.data);
            if (alert.success) {
              const key =
                alert.data.eventType +
                ':' +
                alert.data.runId +
                ':' +
                alert.data.status +
                ':' +
                alert.data.createdAt;
              if (this.seen.has(key)) return;
              this.seen.add(key);
              if (this.seen.size > 256) {
                const first = this.seen.values().next().value;
                if (first) this.seen.delete(first);
              }
              this.options.onAlert(alert.data);
            }
          } else if (envelope.data.type === 'ERROR')
            this.options.onError('A live subscription was rejected. Check resource access.');
        } catch {
          /* Ignore malformed frames without logging their contents. */
        }
      };
      socket.onerror = () => socket.close();
      socket.onclose = () => {
        if (this.socket !== socket || epoch !== this.epoch) return;
        this.socket = null;
        this.clearTimers();
        this.failed();
      };
    } catch {
      if (!this.stopped && epoch === this.epoch) this.failed();
    }
  }
  private failed() {
    if (this.stopped) return;
    this.failures++;
    if (this.failures >= 10) {
      this.stopped = true;
      this.options.onState('OFFLINE');
      return;
    }
    this.options.onState('RECONNECTING');
    const base = Math.min(30000, 1000 * 2 ** (this.failures - 1));
    const jitter = 0.8 + 0.4 * (this.options.random || Math.random)();
    this.timer = setTimeout(() => void this.connect(), base * jitter);
  }
}
