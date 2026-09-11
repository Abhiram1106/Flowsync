import type { Environment } from './resources';
import type { Json } from './api';
export type PipelineStatus =
  | 'QUEUED'
  | 'IN_PROGRESS'
  | 'SUCCESS'
  | 'FAILED'
  | 'CANCELLED'
  | 'SKIPPED'
  | 'UNKNOWN';
export interface LatestStatus {
  pipelineId: string;
  pipelineName: string;
  status: PipelineStatus;
  branch: string | null;
  commitSha: string | null;
  startedAt: string | null;
  completedAt: string | null;
  durationSeconds: number | null;
  runId: string | null;
  hasRun: boolean;
}
export interface Run {
  runId: string;
  pipelineId: string;
  projectId: string;
  externalRunId: string;
  status: PipelineStatus;
  rawStatus: string | null;
  rawConclusion: string | null;
  branch: string | null;
  commitSha: string | null;
  commitMessage: string | null;
  triggeredBy: string | null;
  runUrl: string | null;
  environment: Environment;
  startedAt: string | null;
  completedAt: string | null;
  durationSeconds: number | null;
  failureReason: string | null;
  attempt: number;
  createdAt: string;
  updatedAt: string;
}
export interface RunLog {
  id: string;
  logLevel: 'INFO' | 'WARN' | 'ERROR';
  message: string;
  rawPayload: Record<string, Json> | null;
  status: PipelineStatus;
  createdAt: string;
}
export type HealthBand = 'EXCELLENT' | 'HEALTHY' | 'WARNING' | 'CRITICAL' | 'INSUFFICIENT_DATA';
export interface Health {
  score: number | null;
  band: HealthBand;
  sampleSize: number;
  successRate: number | null;
  recentRate: number | null;
  durationFactor: number | null;
  streakPenalty: number | null;
}
export interface Streak {
  currentFailureStreak: number;
  longestFailureStreak: number;
  lastSuccessAt: string | null;
  lastSuccessRunId: string | null;
  lastFailureAt: string | null;
  lastFailureRunId: string | null;
}
export interface Regression {
  available: boolean;
  baselineSeconds: number | null;
  currentSeconds: number | null;
  regressionRatio: number | null;
  regressionPct: number | null;
  regressed: boolean;
  baselineSamples: number;
  currentSamples: number;
}
export interface Analytics {
  health: Health;
  streak: Streak;
  duration: Regression;
  successRate: number | null;
  completedRuns: number;
}
export interface Comparison {
  pipelineId: string;
  pipelineName: string;
  analytics: Analytics;
}
export interface AlertEvent {
  eventType: string;
  projectId: string;
  pipelineId: string;
  pipelineName: string;
  runId: string;
  status: PipelineStatus;
  branch: string | null;
  commitSha: string | null;
  environment: Environment;
  durationSeconds: number | null;
  severity: 'INFO' | 'WARNING' | 'CRITICAL';
  message: string;
  createdAt: string;
}
