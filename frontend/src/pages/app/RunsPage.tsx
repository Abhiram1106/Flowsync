import { useParams } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Button, Stack, TextField } from '@mui/material';
import { runsApi } from '../../api/runs';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { FilterBar } from '../../components/common/FilterBar';
import { DateRangePicker } from '../../components/common/DateRangePicker';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { ResourcePicker } from '../../components/common/ResourcePicker';
import { RunTable } from '../../components/run/RunTable';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { ENVIRONMENTS, STATUSES } from '../../config/constants';
export default function RunsPage() {
  const { pipelineId } = useParams();
  const f = useQueryParamFilters();
  const params = {
    status: f.values.status,
    environment: f.values.environment,
    projectId: f.values.projectId,
    pipelineId: pipelineId || f.values.pipelineId,
    branch: f.values.branch,
    from: f.values.from,
    to: f.values.to,
    sort: f.values.sort || 'startedAt,desc',
    page: f.page,
    size: 20,
  };
  const q = useQuery({
    queryKey: ['runs', 'list', params],
    queryFn: ({ signal }) => runsApi.list(params, signal),
  });
  return (
    <>
      <PageHeader
        title="Run history"
        description="Persisted executions with provider-reported timing."
        actions={<Button onClick={() => void q.refetch()}>Refresh</Button>}
      />
      <FilterBar
        {...f}
        search={false}
        filters={[
          { name: 'status', label: 'Status', options: STATUSES },
          { name: 'environment', label: 'Environment', options: ENVIRONMENTS },
          {
            name: 'sort',
            label: 'Sort',
            options: [
              'startedAt,desc',
              'startedAt,asc',
              'durationSeconds,desc',
              'durationSeconds,asc',
            ],
          },
        ]}
      />
      <Stack direction={{ xs: 'column', sm: 'row' }} gap={2} mb={2}>
        <ResourcePicker
          kind="project"
          value={f.values.projectId || ''}
          onChange={(value) => f.set('projectId', value)}
        />
        {!pipelineId && (
          <ResourcePicker
            kind="pipeline"
            value={f.values.pipelineId || ''}
            onChange={(value) => f.set('pipelineId', value)}
          />
        )}
        <TextField
          label="Branch"
          value={f.values.branch || ''}
          inputProps={{ maxLength: 100 }}
          onChange={(e) => f.set('branch', e.target.value)}
        />
      </Stack>
      <DateRangePicker values={f.values} set={f.set} />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No runs match these filters. Clear filters or trigger a registered workflow."
        action={<Button onClick={f.clear}>Clear filters</Button>}
      >
        {q.data && <RunTable runs={q.data.content} />}
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
    </>
  );
}
