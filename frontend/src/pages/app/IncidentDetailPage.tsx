import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Button, Grid, Chip, Typography } from '@mui/material';
import { incidentsApi } from '../../api/incidents';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { IncidentTimeline } from '../../components/incident/IncidentTimeline';
import { IncidentActions } from '../../features/incidents/IncidentActions';
import { useWebSocket } from '../../hooks/useWebSocket';
export default function IncidentDetailPage() {
  const { incidentId = '' } = useParams();
  const q = useQuery({
    queryKey: ['incidents', incidentId],
    queryFn: ({ signal }) => incidentsApi.get(incidentId, signal),
  });
  useWebSocket('PIPELINE', q.data?.pipelineId || '');
  return (
    <DataState
      loading={q.isPending}
      hasData={q.data !== undefined}
      error={q.error}
      retry={q.refetch}
    >
      {q.data && (
        <>
          <PageHeader
            title={q.data.title}
            description={q.data.failureCount + ' failed runs · ' + q.data.environment.toLowerCase()}
            actions={
              <Button component={Link} to={'/pipelines/' + q.data.pipelineId}>
                Open pipeline
              </Button>
            }
          />
          <Chip
            label={q.data.state.toLowerCase()}
            color={q.data.state === 'RESOLVED' ? 'success' : 'error'}
            variant="outlined"
            sx={{ mb: 3 }}
          />
          <Grid container spacing={4}>
            <Grid item xs={12} md={7}>
              <Typography variant="h3">Incident timeline</Typography>
              <IncidentTimeline incident={q.data} />
              <Button
                component={Link}
                to={'/pipelines/' + q.data.pipelineId + '/runs/' + q.data.firstFailureRunId}
              >
                First failure
              </Button>
              <Button
                component={Link}
                to={'/pipelines/' + q.data.pipelineId + '/runs/' + q.data.latestFailureRunId}
              >
                Latest failure
              </Button>
            </Grid>
            <Grid item xs={12} md={5}>
              <IncidentActions incident={q.data} />
            </Grid>
          </Grid>
        </>
      )}
    </DataState>
  );
}
