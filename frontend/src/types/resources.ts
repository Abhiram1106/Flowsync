import type { LatestStatus } from './monitoring';
export type Environment = 'DEVELOPMENT' | 'STAGING' | 'PRODUCTION';
export interface ProjectInput {
  name: string;
  description: string;
  repositoryUrl: string;
  isActive: boolean;
}
export interface Project extends Omit<ProjectInput, 'description' | 'repositoryUrl'> {
  description: string | null;
  repositoryUrl: string | null;
  id: string;
  ownerId: string;
  slug: string;
  createdAt: string;
  updatedAt: string;
  pipelineCount: number;
  runCount: number;
  successfulRuns: number;
  failedRuns: number;
  runningPipelines: number;
  environments: Environment[];
  lastActivityAt: string | null;
}
export interface PipelineInput {
  name: string;
  provider: 'GITHUB_ACTIONS';
  repositoryOwner: string;
  repositoryName: string;
  workflowName: string;
  environment: Environment;
  isActive: boolean;
}
export interface Pipeline extends PipelineInput {
  id: string;
  projectId: string;
  webhookUrl: string;
  webhookSecretLast4: string;
  createdAt: string;
  updatedAt: string;
  latestStatus: LatestStatus;
  runCount: number;
}
export interface Credentials {
  webhookSecret: string;
  ingestToken: string;
}
export interface PipelineCreated extends Credentials {
  id: string;
  name: string;
  webhookUrl: string;
  pipeline: Pipeline;
}
export interface PipelineRotated extends Credentials {
  pipelineId: string;
  webhookSecretLast4: string;
}
