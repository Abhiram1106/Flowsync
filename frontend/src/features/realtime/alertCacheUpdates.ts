import type { QueryClient } from '@tanstack/react-query';
import type { AlertEvent, Run } from '../../types/monitoring';
import type { Page } from '../../types/api';
import type { Pipeline } from '../../types/resources';
import type { Dashboard } from '../../types/operations';
export function applyAlert(client: QueryClient, event: AlertEvent) {
  const patch = (run: Run): Run =>
    run.runId === event.runId && run.updatedAt <= event.createdAt
      ? {
          ...run,
          status: event.status,
          durationSeconds: event.durationSeconds,
        }
      : run;
  client.setQueriesData<Page<Run>>({ queryKey: ['runs', 'list'] }, (old) =>
    old ? { ...old, content: old.content.map(patch) } : old,
  );
  client.setQueriesData<Page<Run>>({ queryKey: ['runs', 'pipeline'] }, (old) =>
    old ? { ...old, content: old.content.map(patch) } : old,
  );
  client.setQueryData<Run>(['runs', 'detail', event.runId], (old) => (old ? patch(old) : old));
  client.setQueryData<Dashboard>(['dashboard', 'summary'], (old) =>
    old ? { ...old, recentRuns: old.recentRuns.map(patch) } : old,
  );
  const patchPipeline = (p: Pipeline) =>
    p.id === event.pipelineId && p.latestStatus.runId === event.runId
      ? {
          ...p,
          latestStatus: {
            ...p.latestStatus,
            status: event.status,
            durationSeconds: event.durationSeconds,
          },
        }
      : p;
  client.setQueryData<Pipeline>(['pipelines', event.pipelineId], (old) =>
    old ? patchPipeline(old) : old,
  );
  client.setQueriesData<Page<Pipeline>>({ queryKey: ['pipelines', 'list'] }, (old) =>
    old ? { ...old, content: old.content.map(patchPipeline) } : old,
  );
  for (const key of [
    'runs',
    'pipelines',
    'projects',
    'dashboard',
    'analytics',
    'incidents',
    'notifications',
    'environments',
    'deliveries',
    'search',
  ])
    void client.invalidateQueries({ queryKey: [key] });
}
