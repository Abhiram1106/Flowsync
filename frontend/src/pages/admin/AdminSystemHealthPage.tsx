import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Grid, Typography } from '@mui/material';
import { operationsApi } from '../../api/operations';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { StatCard } from '../../components/common/StatCard';
import { formatDuration } from '../../utils/formatters';
export default function AdminSystemHealthPage() {
  const q = useQuery({
    queryKey: ['system-health'],
    queryFn: ({ signal }) => operationsApi.health(signal),
    refetchInterval: 30000,
  });
  return (
    <>
      <PageHeader
        title="System health"
        description="Refreshes every 30 seconds while this page is open."
        actions={<Button onClick={() => void q.refetch()}>Check now</Button>}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
      >
        {q.data && (
          <>
            <Alert severity={q.data.status === 'UP' ? 'success' : 'warning'} sx={{ mb: 3 }}>
              Installation {q.data.status.toLowerCase()} · version {q.data.version}
            </Alert>
            <Grid container spacing={2}>
              {[
                ['MongoDB', q.data.mongoStatus],
                ['Mongo latency', q.data.mongoLatencyMs.toFixed(1) + ' ms'],
                ['Live sessions', q.data.activeSessions],
                ['Subscriptions', q.data.totalSubscriptions],
                ['Uptime', formatDuration(q.data.uptimeSeconds)],
                ...Object.entries(q.data.ingestion).map(([k, v]) => ['Ingestion ' + k, v]),
              ].map(([label, value]) => (
                <Grid item xs={12} sm={6} md={4} key={String(label)}>
                  <StatCard label={String(label)} value={value} />
                </Grid>
              ))}
            </Grid>
            <Typography color="text.secondary" mt={3}>
              In-memory counters reset when the backend restarts. Persisted delivery records remain
              in the inspector until their retention period expires.
            </Typography>
          </>
        )}
      </DataState>
    </>
  );
}
