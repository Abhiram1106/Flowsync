import { useQuery } from '@tanstack/react-query';
import { Grid, Card, CardContent, Typography, Button, Stack } from '@mui/material';
import { Link } from 'react-router-dom';
import { dashboardApi } from '../../api/dashboard';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { EnvironmentBadge } from '../../components/common/StatusBadges';
import { SuccessRatePie } from '../../components/charts/SuccessRatePie';
export default function EnvironmentsPage() {
  const q = useQuery({
    queryKey: ['environments'],
    queryFn: ({ signal }) => dashboardApi.environments(signal),
  });
  return (
    <>
      <PageHeader
        title="Environments"
        description="Execution health by deployment environment."
        actions={<Button onClick={() => void q.refetch()}>Refresh</Button>}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.length === 0}
        emptyMessage="No environments are available yet."
      >
        <Grid container spacing={3}>
          {q.data?.map((e) => (
            <Grid item xs={12} md={4} key={e.environment}>
              <Card>
                <CardContent>
                  <EnvironmentBadge environment={e.environment} />
                  <Stack gap={1} mt={3}>
                    <Typography>
                      {e.projects} projects · {e.pipelines} pipelines
                    </Typography>
                    <Typography>
                      {e.runningPipelines} running · {e.openIncidents} open incidents
                    </Typography>
                    <Typography>Health: {e.healthScore ?? 'Not enough data'}</Typography>
                    <Typography>
                      {e.successfulRuns} succeeded · {e.failedRuns} failed
                    </Typography>
                  </Stack>
                  <SuccessRatePie success={e.successfulRuns} failed={e.failedRuns} />
                  <Button component={Link} to={'/pipelines?environment=' + e.environment}>
                    View pipelines
                  </Button>
                  <Button component={Link} to={'/runs?environment=' + e.environment}>
                    View runs
                  </Button>
                </CardContent>
              </Card>
            </Grid>
          ))}
        </Grid>
      </DataState>
    </>
  );
}
