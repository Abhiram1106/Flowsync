import type { Environment, Project } from './resources';
import type { Run } from './monitoring';
import type { Json } from './api';
export interface Incident {
  id: string;
  pipelineId: string;
  projectId: string;
  environment: Environment;
  state: 'OPEN' | 'ACKNOWLEDGED' | 'RESOLVED';
  title: string;
  failureCount: number;
  firstFailureRunId: string;
  firstOccurredAt: string;
  latestFailureRunId: string;
  latestOccurredAt: string;
  resolvedByRunId: string | null;
  resolvedByUserId: string | null;
  resolvedAt: string | null;
  resolvedAutomatically: boolean;
  acknowledgedBy: string | null;
  acknowledgedAt: string | null;
  notes: { authorId: string; authorName: string; body: string; createdAt: string }[];
  createdAt: string;
  updatedAt: string;
}
export interface Notification {
  id: string;
  type: string;
  severity: 'INFO' | 'WARNING' | 'CRITICAL';
  title: string;
  message: string;
  projectId: string | null;
  pipelineId: string | null;
  runId: string | null;
  incidentId: string | null;
  read: boolean;
  readAt: string | null;
  createdAt: string;
}
export interface Activity {
  type: string;
  icon: string;
  severity: string;
  title: string;
  description: string;
  timestamp: string;
  links: Record<string, string>;
}
export interface Dashboard {
  totalProjects: number;
  totalPipelines: number;
  successfulRuns: number;
  failedRuns: number;
  runningPipelines: number;
  queuedRuns: number;
  openIncidents: number;
  healthScore: number | null;
  recentRuns: Run[];
  recentIncidents: Incident[];
  recentActivity: Activity[];
}
export interface EnvironmentSummary {
  environment: Environment;
  projects: number;
  pipelines: number;
  successfulRuns: number;
  failedRuns: number;
  runningPipelines: number;
  openIncidents: number;
  healthScore: number | null;
}
export interface ProjectSummary {
  project: Project;
  healthScore: number | null;
  recentRuns: Run[];
  incidents: Incident[];
  activity: Activity[];
}
export interface FailureBucket {
  date: string;
  success: number;
  failed: number;
}
export interface SearchHit {
  id: string;
  title: string;
  subtitle: string;
  url: string;
}
export interface SearchResults {
  projects: SearchHit[];
  pipelines: SearchHit[];
  runs: SearchHit[];
  incidents: SearchHit[];
}
export interface Delivery {
  id: string;
  provider: string;
  eventType: string;
  deliveryId: string;
  repositoryFullName: string | null;
  pipelineId: string | null;
  signatureValid: boolean;
  processed: boolean;
  duplicate: boolean;
  failureReason: string | null;
  errorCode: string | null;
  processingDurationMs: number;
  httpStatus: number;
  receivedAt: string;
  createdAt: string;
}
export interface AuditLog {
  id: string;
  actorId: string | null;
  actorEmail: string | null;
  action: string;
  resourceType: string;
  resourceId: string | null;
  ipAddress: string | null;
  userAgent: string | null;
  correlationId: string | null;
  metadata: Record<string, Json>;
  outcome: 'SUCCESS' | 'FAILURE';
  createdAt: string;
}
export interface SystemHealth {
  status: string;
  mongoStatus: string;
  mongoLatencyMs: number;
  activeSessions: number;
  totalSubscriptions: number;
  ingestion: { received: number; valid: number; rejected: number; duplicate: number };
  uptimeSeconds: number;
  version: string;
}
