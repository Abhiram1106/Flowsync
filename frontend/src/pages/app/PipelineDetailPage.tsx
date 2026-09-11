import { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Alert,
  Button,
  Grid,
  Stack,
  Typography,
  TextField,
  FormControlLabel,
  Switch,
} from '@mui/material';
import { pipelinesApi } from '../../api/pipelines';
import { runsApi } from '../../api/runs';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { ConfirmationDialog } from '../../components/common/ConfirmationDialog';
import { SecretRevealDialog } from '../../components/common/SecretRevealDialog';
import { PipelineFormDialog } from '../../features/pipelines/PipelineFormDialog';
import { PipelineStatusBadge, EnvironmentBadge } from '../../components/common/StatusBadges';
import { HealthScoreCard } from '../../components/pipeline/HealthScoreCard';
import { FailureStreakChip } from '../../components/pipeline/FailureStreakChip';
import { DurationRegressionAlert } from '../../components/pipeline/DurationRegressionAlert';
import { DurationChart } from '../../components/charts/DurationChart';
import { RunTable } from '../../components/run/RunTable';
import { useToast } from '../../components/common/ToastProvider';
import { asApiError } from '../../api/axiosClient';
import type { Credentials } from '../../types/resources';
import { useWebSocket } from '../../hooks/useWebSocket';
export default function PipelineDetailPage() {
  const { pipelineId = '' } = useParams();
  const navigate = useNavigate();
  const cache = useQueryClient();
  const toast = useToast();
  const [edit, setEdit] = useState(false);
  const [confirm, setConfirm] = useState<'delete' | 'rotate' | null>(null);
  const [credentials, setCredentials] = useState<Credentials | null>(null);
  const [live, setLive] = useState(true);
  useWebSocket('PIPELINE', pipelineId, live);
  const q = useQuery({
    queryKey: ['pipelines', pipelineId],
    queryFn: ({ signal }) => pipelinesApi.get(pipelineId, signal),
  });
  const a = useQuery({
    queryKey: ['analytics', pipelineId],
    queryFn: ({ signal }) => pipelinesApi.analytics(pipelineId, signal),
  });
  const r = useQuery({
    queryKey: ['runs', 'pipeline', pipelineId],
    queryFn: ({ signal }) => runsApi.list({ pipelineId, size: 20 }, signal),
  });
  const mutate = useMutation({
    mutationFn: async () => {
      if (confirm === 'delete') {
        await pipelinesApi.remove(pipelineId);
        navigate('/pipelines');
      } else {
        const v = await pipelinesApi.rotate(pipelineId);
        setCredentials({ webhookSecret: v.webhookSecret, ingestToken: v.ingestToken });
      }
    },
    onSuccess: async () => {
      setConfirm(null);
      await cache.invalidateQueries();
      toast('Pipeline updated.');
    },
    onError: (e) => toast(asApiError(e).message, 'error'),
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
            title={q.data.name}
            description={
              q.data.repositoryOwner + '/' + q.data.repositoryName + ' · ' + q.data.workflowName
            }
            actions={
              <>
                <Button onClick={() => setEdit(true)}>Edit</Button>
                <Button color="error" onClick={() => setConfirm('delete')}>
                  Delete
                </Button>
                <Button
                  variant="contained"
                  component={Link}
                  to={'/pipelines/' + pipelineId + '/runs'}
                >
                  View run history
                </Button>
              </>
            }
          />
          <Stack direction="row" flexWrap="wrap" gap={2} mb={3}>
            <PipelineStatusBadge status={q.data.latestStatus.status} />
            <EnvironmentBadge environment={q.data.environment} />
            <FormControlLabel
              label="Subscribe to live alerts"
              control={<Switch checked={live} onChange={(_, v) => setLive(v)} />}
            />
          </Stack>
          {!q.data.isActive && (
            <Alert severity="warning" sx={{ mb: 2 }}>
              This pipeline is disabled. New events will be rejected.
            </Alert>
          )}
          <DataState
            loading={a.isPending}
            hasData={a.data !== undefined}
            error={a.error}
            retry={a.refetch}
          >
            {a.data && (
              <Grid container spacing={3}>
                <Grid item xs={12} md={6}>
                  <HealthScoreCard health={a.data.health} />
                </Grid>
                <Grid item xs={12} md={6}>
                  <Stack gap={3}>
                    <FailureStreakChip streak={a.data.streak} />
                    <DurationRegressionAlert regression={a.data.duration} />
                  </Stack>
                </Grid>
              </Grid>
            )}
          </DataState>
          <Typography variant="h3" mt={4} mb={2}>
            Webhook configuration
          </Typography>
          <Stack gap={2}>
            <TextField
              label="GitHub webhook URL"
              value={q.data.webhookUrl}
              InputProps={{ readOnly: true }}
            />
            <Typography variant="body2" color="text.secondary">
              Secret configured · ending in {q.data.webhookSecretLast4}. Register this URL with JSON
              content type and workflow_run events in GitHub.
            </Typography>
            <Button sx={{ alignSelf: 'flex-start' }} onClick={() => setConfirm('rotate')}>
              Rotate secret and ingest token
            </Button>
          </Stack>
          <Typography variant="h3" mt={4} mb={2}>
            Recent executions
          </Typography>
          <DataState
            loading={r.isPending}
            hasData={r.data !== undefined}
            error={r.error}
            retry={r.refetch}
            empty={r.data?.content.length === 0}
            emptyMessage="No runs yet. Configure the webhook, then trigger the workflow on GitHub."
          >
            {r.data && (
              <>
                <RunTable runs={r.data.content} />
                <Typography variant="h3" mt={3}>
                  Recorded durations
                </Typography>
                <DurationChart runs={r.data.content} />
              </>
            )}
          </DataState>
          {edit && (
            <PipelineFormDialog
              pipeline={q.data}
              projectId={q.data.projectId}
              onClose={() => setEdit(false)}
            />
          )}
          <ConfirmationDialog
            open={!!confirm}
            busy={mutate.isPending}
            title={
              confirm === 'delete' ? 'Delete ' + q.data.name + '?' : 'Rotate both credentials?'
            }
            description={
              confirm === 'delete'
                ? 'This deletes ' +
                  q.data.runCount +
                  ' runs, logs, incidents and notifications. Audit metadata is retained.'
                : 'The existing GitHub webhook secret and fallback ingest token stop working immediately. Update both configurations with the new credentials.'
            }
            onCancel={() => setConfirm(null)}
            onConfirm={() => mutate.mutate()}
          />
          <SecretRevealDialog credentials={credentials} onClose={() => setCredentials(null)} />
        </>
      )}
    </DataState>
  );
}
