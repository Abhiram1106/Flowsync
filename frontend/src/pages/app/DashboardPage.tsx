import { useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Grid, Typography, Stack, Paper } from '@mui/material';
import { Link } from 'react-router-dom';
import { dashboardApi } from '../../api/dashboard';
import { projectsApi } from '../../api/projects';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { StatCard } from '../../components/common/StatCard';
import { RunTable } from '../../components/run/RunTable';
import { IncidentCard } from '../../components/incident/IncidentCard';
import { ActivityTimeline } from '../../components/common/ActivityTimeline';
import { FailureTrendChart } from '../../components/charts/FailureTrendChart';
import { useSocketClient } from '../../features/realtime/WebSocketProvider';
export default function DashboardPage() {
  const q = useQuery({
    queryKey: ['dashboard', 'summary'],
    queryFn: ({ signal }) => dashboardApi.summary(signal),
  });
  const trend = useQuery({
    queryKey: ['dashboard', 'trend'],
    queryFn: ({ signal }) => dashboardApi.trend(14, signal),
  });
  const projects = useQuery({
    queryKey: ['projects', 'live-scope'],
    queryFn: ({ signal }) => projectsApi.list({ size: 19 }, signal),
  });
  const socket = useSocketClient();
  useEffect(() => {
    const stop = projects.data?.content.map((p) => socket?.subscribe('PROJECT', p.id));
    return () => stop?.forEach((s) => s?.());
  }, [socket, projects.data]);
  return (
    <>
      <PageHeader
        title="Overview"
        description="Your pipeline activity, health and incidents."
        actions={
          <>
            <Button
              onClick={() => {
                void q.refetch();
                void trend.refetch();
              }}
            >
              Refresh
            </Button>
            <Button variant="contained" component={Link} to="/projects">
              Create project
            </Button>
          </>
        }
      />
      <Stack direction="row" gap={1} mb={3} flexWrap="wrap">
        <Button component={Link} to="/projects">
          Add pipeline
        </Button>
        <Button component={Link} to="/runs">
          View runs
        </Button>
        <Button component={Link} to="/notifications">
          View alerts
        </Button>
      </Stack>
      {projects.data && projects.data.totalElements > 19 && (
        <Alert severity="info" sx={{ mb: 2 }}>
          Live alerts cover the first 19 projects here. Open a project or pipeline to monitor it
          directly. Refresh loads the full portfolio summary.
        </Alert>
      )}
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.totalProjects === 0}
        emptyMessage="No projects yet — create your first project to start monitoring CI/CD pipelines."
        action={
          <Button variant="contained" component={Link} to="/projects">
            Create your first project
          </Button>
        }
      >
        {q.data && (
          <>
            <Grid container spacing={2} mb={3}>
              {[
                ['Projects', q.data.totalProjects],
                ['Pipelines', q.data.totalPipelines],
                ['Succeeded', q.data.successfulRuns],
                ['Failed', q.data.failedRuns],
                ['Running pipelines', q.data.runningPipelines],
                ['Health', q.data.healthScore],
              ].map(([label, value]) => (
                <Grid item xs={6} md={4} xl={2} key={String(label)}>
                  <StatCard label={String(label)} value={value} />
                </Grid>
              ))}
            </Grid>
            <Grid container spacing={3}>
              <Grid item xs={12} lg={8}>
                <Paper variant="outlined" sx={{ p: 3 }}>
                  <Typography variant="h3" mb={2}>
                    Run outcomes · last 14 days
                  </Typography>
                  <DataState
                    loading={trend.isPending}
                    hasData={trend.data !== undefined}
                    error={trend.error}
                    retry={trend.refetch}
                  >
                    {trend.data && <FailureTrendChart data={trend.data} />}
                  </DataState>
                </Paper>
              </Grid>
              <Grid item xs={12} lg={4}>
                <Paper variant="outlined" sx={{ p: 3, height: '100%' }}>
                  <Typography variant="h3" mb={2}>
                    Needs attention
                  </Typography>
                  <Typography variant="h2" color={q.data.openIncidents ? 'error' : 'text.primary'}>
                    {q.data.openIncidents}
                  </Typography>
                  <Typography color="text.secondary" mb={2}>
                    open or acknowledged incidents
                  </Typography>
                  <Typography>{q.data.queuedRuns} queued runs</Typography>
                  <Button component={Link} to="/incidents">
                    Investigate incidents
                  </Button>
                </Paper>
              </Grid>
            </Grid>
            <Typography variant="h3" mt={4} mb={2}>
              Recent runs
            </Typography>
            {q.data.recentRuns.length ? (
              <RunTable runs={q.data.recentRuns} />
            ) : (
              <Alert severity="info">
                Waiting for the first workflow event. Register a pipeline and configure GitHub.
              </Alert>
            )}
            <Typography variant="h3" mt={4} mb={2}>
              Recent incidents
            </Typography>
            <Grid container spacing={2}>
              {q.data.recentIncidents.map((i) => (
                <Grid item xs={12} md={6} key={i.id}>
                  <IncidentCard incident={i} />
                </Grid>
              ))}
            </Grid>
            {!q.data.recentIncidents.length && (
              <Typography color="text.secondary">No incidents recorded.</Typography>
            )}
            <Typography variant="h3" mt={4} mb={2}>
              Activity
            </Typography>
            <ActivityTimeline entries={q.data.recentActivity} />
          </>
        )}
      </DataState>
    </>
  );
}
