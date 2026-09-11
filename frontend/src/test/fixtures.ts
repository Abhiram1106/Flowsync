import type { User, Session } from '../types/auth';
import type { Dashboard, Incident, Notification } from '../types/operations';
import type { Page } from '../types/api';
import type { AlertEvent, Run } from '../types/monitoring';
export const id = 'a'.repeat(24),
  pipelineId = 'b'.repeat(24),
  runId = 'c'.repeat(24);
export const now = '2026-05-27T10:04:12Z';
export const user: User = {
  id,
  name: 'Test user',
  email: 'test@example.test',
  role: 'USER',
  enabled: true,
  lastLoginAt: now,
  createdAt: now,
  updatedAt: now,
};
export const session: Session = {
  accessToken: 'test-access-token',
  tokenType: 'Bearer',
  expiresInSeconds: 900,
  user,
};
export function envelope<T>(data: T) {
  return { success: true, message: 'OK', data, timestamp: now };
}
export function page<T>(content: T[]): Page<T> {
  return {
    content,
    page: 0,
    size: 20,
    totalElements: content.length,
    totalPages: content.length ? 1 : 0,
    hasNext: false,
  };
}
export const run: Run = {
  runId,
  pipelineId,
  projectId: id,
  externalRunId: '42',
  status: 'FAILED',
  rawStatus: 'completed',
  rawConclusion: 'failure',
  branch: 'main',
  commitSha: 'abc123',
  commitMessage: 'Test change',
  triggeredBy: 'test-runner',
  runUrl: 'https://github.com/example/test/actions/runs/42',
  environment: 'PRODUCTION',
  startedAt: now,
  completedAt: now,
  durationSeconds: 90,
  failureReason: null,
  attempt: 1,
  createdAt: now,
  updatedAt: now,
};
export const incident: Incident = {
  id: 'd'.repeat(24),
  pipelineId,
  projectId: id,
  environment: 'PRODUCTION',
  state: 'OPEN',
  title: 'Repeated test failures',
  failureCount: 3,
  firstFailureRunId: runId,
  firstOccurredAt: now,
  latestFailureRunId: runId,
  latestOccurredAt: now,
  resolvedByRunId: null,
  resolvedByUserId: null,
  resolvedAt: null,
  resolvedAutomatically: false,
  acknowledgedBy: null,
  acknowledgedAt: null,
  notes: [],
  createdAt: now,
  updatedAt: now,
};
export const notification: Notification = {
  id: 'e'.repeat(24),
  type: 'PIPELINE_RUN_COMPLETED',
  severity: 'CRITICAL',
  title: 'Test pipeline failed',
  message: 'A test pipeline failed on main.',
  projectId: id,
  pipelineId,
  runId,
  incidentId: null,
  read: false,
  readAt: null,
  createdAt: now,
};
export const dashboard: Dashboard = {
  totalProjects: 1,
  totalPipelines: 1,
  successfulRuns: 8,
  failedRuns: 3,
  runningPipelines: 0,
  queuedRuns: 0,
  openIncidents: 1,
  healthScore: 63,
  recentRuns: [run],
  recentIncidents: [incident],
  recentActivity: [],
};
export const alert: AlertEvent = {
  eventType: 'PIPELINE_RUN_COMPLETED',
  projectId: id,
  pipelineId,
  pipelineName: 'Test pipeline',
  runId,
  status: 'FAILED',
  branch: 'main',
  commitSha: 'abc123',
  environment: 'PRODUCTION',
  durationSeconds: 90,
  severity: 'CRITICAL',
  message: 'Test pipeline failed',
  createdAt: now,
};
