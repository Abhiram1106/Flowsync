import { useParams, Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { Alert, Button, Card, CardContent, Grid, Stack, Typography } from '@mui/material';
import { runsApi } from '../../api/runs';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { PipelineStatusBadge, EnvironmentBadge } from '../../components/common/StatusBadges';
import { RunTimeline } from '../../components/run/RunTimeline';
import { RunLogs } from '../../components/run/RunLogs';
import { formatDuration } from '../../utils/formatters';
import { safeExternal } from '../../utils/safeNavigation';
import { MONO } from '../../config/constants';
import { useWebSocket } from '../../hooks/useWebSocket';
export default function RunDetailPage() {
  const { pipelineId = '', runId = '' } = useParams();
  useWebSocket('PIPELINE', pipelineId);
  const q = useQuery({
    queryKey: ['runs', 'detail', runId],
    queryFn: ({ signal }) => runsApi.get(pipelineId, runId, signal),
  });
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
            title={'Run #' + q.data.externalRunId}
            description={'Attempt ' + q.data.attempt}
            actions={
              <>
                <Button component={Link} to={'/pipelines/' + pipelineId}>
                  Pipeline
                </Button>
                {safeExternal(q.data.runUrl) && (
                  <Button
                    variant="contained"
                    href={safeExternal(q.data.runUrl)!}
                    target="_blank"
                    rel="noopener noreferrer"
                  >
                    Open on GitHub
                  </Button>
                )}
              </>
            }
          />
          <Stack direction="row" gap={2} mb={3}>
            <PipelineStatusBadge status={q.data.status} />
            <EnvironmentBadge environment={q.data.environment} />
          </Stack>
          {q.data.failureReason && (
            <Alert severity="error" sx={{ mb: 2 }}>
              {q.data.failureReason}
            </Alert>
          )}
          <Grid container spacing={3}>
            <Grid item xs={12} md={6}>
              <Card>
                <CardContent>
                  {[
                    ['Run ID', q.data.runId],
                    ['Branch', q.data.branch],
                    ['Commit', q.data.commitSha],
                    ['Commit message', q.data.commitMessage],
                    ['Triggered by', q.data.triggeredBy],
                    ['Provider status', q.data.rawStatus],
                    ['Provider conclusion', q.data.rawConclusion],
                    ['Duration', formatDuration(q.data.durationSeconds)],
                  ].map(([label, value]) => (
                    <Stack key={label} mb={2}>
                      <Typography variant="caption" color="text.secondary">
                        {label}
                      </Typography>
                      <Typography fontFamily={MONO} sx={{ overflowWrap: 'anywhere' }}>
                        {value || 'Not recorded'}
                      </Typography>
                    </Stack>
                  ))}
                </CardContent>
              </Card>
            </Grid>
            <Grid item xs={12} md={6}>
              <RunTimeline run={q.data} />
            </Grid>
          </Grid>
          <Typography variant="h3" mt={4} mb={2}>
            Event logs
          </Typography>
          <RunLogs runId={runId} />
        </>
      )}
    </DataState>
  );
}
