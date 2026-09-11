import { useQuery } from '@tanstack/react-query';
import { Button, Grid } from '@mui/material';
import { Link } from 'react-router-dom';
import { pipelinesApi } from '../../api/pipelines';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { FilterBar } from '../../components/common/FilterBar';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { PipelineCard } from '../../components/pipeline/PipelineCard';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { ENVIRONMENTS, STATUSES } from '../../config/constants';
export default function PipelinesPage() {
  const f = useQueryParamFilters();
  const q = useQuery({
    queryKey: ['pipelines', 'list', f.values],
    queryFn: ({ signal }) =>
      pipelinesApi.list(
        {
          search: f.values.search,
          environment: f.values.environment,
          status: f.values.status,
          page: f.page,
          size: 20,
        },
        signal,
      ),
  });
  return (
    <>
      <PageHeader
        title="Pipelines"
        description="Workflow status across your accessible projects."
        actions={
          <>
            <Button component={Link} to="/pipelines/compare">
              Compare pipelines
            </Button>
            <Button onClick={() => void q.refetch()}>Refresh</Button>
            <Button variant="contained" component={Link} to="/projects">
              Choose project to add pipeline
            </Button>
          </>
        }
      />
      <FilterBar
        {...f}
        filters={[
          { name: 'environment', label: 'Environment', options: ENVIRONMENTS },
          { name: 'status', label: 'Latest status', options: STATUSES },
        ]}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No pipelines match. Register a pipeline from its project or clear filters."
        action={
          <Button component={Link} to="/projects">
            Open projects
          </Button>
        }
      >
        <Grid container spacing={2}>
          {q.data?.content.map((p) => (
            <Grid item xs={12} md={6} xl={4} key={p.id}>
              <PipelineCard pipeline={p} />
            </Grid>
          ))}
        </Grid>
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
    </>
  );
}
