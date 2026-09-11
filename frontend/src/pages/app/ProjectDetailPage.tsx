import { useState } from 'react';
import { useNavigate, useParams, Link } from 'react-router-dom';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Grid, Stack, Typography, Alert } from '@mui/material';
import { projectsApi } from '../../api/projects';
import { pipelinesApi } from '../../api/pipelines';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { ConfirmationDialog } from '../../components/common/ConfirmationDialog';
import { SecretRevealDialog } from '../../components/common/SecretRevealDialog';
import { ProjectFormDialog } from '../../features/projects/ProjectFormDialog';
import { PipelineFormDialog } from '../../features/pipelines/PipelineFormDialog';
import { PipelineCard } from '../../components/pipeline/PipelineCard';
import { RunTable } from '../../components/run/RunTable';
import { ActivityTimeline } from '../../components/common/ActivityTimeline';
import { StatCard } from '../../components/common/StatCard';
import { useToast } from '../../components/common/ToastProvider';
import { asApiError } from '../../api/axiosClient';
import type { Credentials } from '../../types/resources';
import { useWebSocket } from '../../hooks/useWebSocket';
export default function ProjectDetailPage() {
  const { projectId = '' } = useParams();
  const navigate = useNavigate();
  const cache = useQueryClient();
  const toast = useToast();
  const [edit, setEdit] = useState(false);
  const [create, setCreate] = useState(false);
  const [remove, setRemove] = useState(false);
  const [credentials, setCredentials] = useState<Credentials | null>(null);
  const [page, setPage] = useState(0);
  const q = useQuery({
    queryKey: ['projects', projectId, 'summary'],
    queryFn: ({ signal }) => projectsApi.summary(projectId, signal),
  });
  const p = useQuery({
    queryKey: ['pipelines', 'project', projectId, page],
    queryFn: ({ signal }) => pipelinesApi.byProject(projectId, { page, size: 20 }, signal),
  });
  useWebSocket('PROJECT', projectId);
  const deletion = useMutation({
    mutationFn: () => projectsApi.remove(projectId),
    onSuccess: async () => {
      await cache.invalidateQueries();
      toast('Project deleted.');
      navigate('/projects');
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
            title={q.data.project.name}
            description={q.data.project.description || 'Project overview'}
            actions={
              <>
                <Button onClick={() => setEdit(true)}>Edit</Button>
                <Button color="error" onClick={() => setRemove(true)}>
                  Delete
                </Button>
                <Button variant="contained" onClick={() => setCreate(true)}>
                  Add pipeline
                </Button>
              </>
            }
          />
          {!q.data.project.isActive && (
            <Alert severity="warning" sx={{ mb: 2 }}>
              This project is disabled.
            </Alert>
          )}
          <Grid container spacing={2} mb={3}>
            {[
              ['Pipelines', q.data.project.pipelineCount],
              ['Recorded runs', q.data.project.runCount],
              ['Failed runs', q.data.project.failedRuns],
              ['Health', q.data.healthScore],
            ].map(([label, value]) => (
              <Grid item xs={6} md={3} key={String(label)}>
                <StatCard label={String(label)} value={value} />
              </Grid>
            ))}
          </Grid>
          <Typography variant="h3" mb={2}>
            Pipelines
          </Typography>
          <DataState
            loading={p.isPending}
            hasData={p.data !== undefined}
            error={p.error}
            retry={p.refetch}
            empty={p.data?.content.length === 0}
            emptyMessage="Register a workflow to start monitoring this project."
            action={<Button onClick={() => setCreate(true)}>Add pipeline</Button>}
          >
            <Grid container spacing={2}>
              {p.data?.content.map((pipeline) => (
                <Grid item xs={12} md={6} key={pipeline.id}>
                  <PipelineCard pipeline={pipeline} />
                </Grid>
              ))}
            </Grid>
          </DataState>
          <PageControls data={p.data} onPage={setPage} />
          <Stack direction="row" justifyContent="space-between" mt={4} mb={2}>
            <Typography variant="h3">Recent runs</Typography>
            <Button component={Link} to={'/runs?projectId=' + projectId}>
              View all runs
            </Button>
          </Stack>
          {q.data.recentRuns.length ? (
            <RunTable runs={q.data.recentRuns} />
          ) : (
            <Alert severity="info">No runs recorded yet.</Alert>
          )}
          <Typography variant="h3" mt={4} mb={2}>
            Activity
          </Typography>
          <ActivityTimeline entries={q.data.activity} />
          {edit && <ProjectFormDialog project={q.data.project} onClose={() => setEdit(false)} />}
          <ConfirmationDialog
            open={remove}
            busy={deletion.isPending}
            title={'Delete ' + q.data.project.name + '?'}
            description={
              'This deletes ' +
              q.data.project.pipelineCount +
              ' pipelines and ' +
              q.data.project.runCount +
              ' runs, including logs, incidents and notifications. Audit metadata is retained.'
            }
            onCancel={() => setRemove(false)}
            onConfirm={() => deletion.mutate()}
          />
        </>
      )}
      {create && (
        <PipelineFormDialog
          projectId={projectId}
          onClose={() => setCreate(false)}
          onCreated={setCredentials}
        />
      )}
      <SecretRevealDialog credentials={credentials} onClose={() => setCredentials(null)} />
    </DataState>
  );
}
