import { useQuery } from '@tanstack/react-query';
import { Button, Grid } from '@mui/material';
import { incidentsApi } from '../../api/incidents';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { FilterBar } from '../../components/common/FilterBar';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { IncidentCard } from '../../components/incident/IncidentCard';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { ENVIRONMENTS } from '../../config/constants';
export default function IncidentsPage() {
  const f = useQueryParamFilters();
  const q = useQuery({
    queryKey: ['incidents', 'list', f.values],
    queryFn: ({ signal }) =>
      incidentsApi.list(
        {
          state: f.values.state,
          environment: f.values.environment,
          pipelineId: f.values.pipelineId,
          page: f.page,
          size: 20,
        },
        signal,
      ),
  });
  return (
    <>
      <PageHeader
        title="Incidents"
        description="Repeated failures and the work to resolve them."
        actions={<Button onClick={() => void q.refetch()}>Refresh</Button>}
      />
      <FilterBar
        {...f}
        search={false}
        filters={[
          { name: 'state', label: 'State', options: ['OPEN', 'ACKNOWLEDGED', 'RESOLVED'] },
          { name: 'environment', label: 'Environment', options: ENVIRONMENTS },
        ]}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No matching incidents. Incidents open when a pipeline reaches its failure threshold."
        action={<Button onClick={f.clear}>Clear filters</Button>}
      >
        <Grid container spacing={2}>
          {q.data?.content.map((i) => (
            <Grid item xs={12} md={6} key={i.id}>
              <IncidentCard incident={i} />
            </Grid>
          ))}
        </Grid>
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
    </>
  );
}
