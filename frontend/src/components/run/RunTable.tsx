import { Button, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import type { Run } from '../../types/monitoring';
import { ResponsiveDataTable } from '../common/ResponsiveDataTable';
import { PipelineStatusBadge, EnvironmentBadge } from '../common/StatusBadges';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
import { formatDuration } from '../../utils/formatters';
import { MONO } from '../../config/constants';
export function RunTable({ runs }: { runs: Run[] }) {
  return (
    <ResponsiveDataTable
      rows={runs}
      rowKey={(r) => r.runId}
      caption="Pipeline execution history"
      columns={[
        {
          label: 'Run',
          render: (r) => (
            <>
              <Button component={Link} to={'/pipelines/' + r.pipelineId + '/runs/' + r.runId}>
                #{r.externalRunId}
              </Button>
              <Typography variant="caption" display="block" color="text.secondary">
                Attempt {r.attempt} · {r.triggeredBy || 'Actor not recorded'}
              </Typography>
            </>
          ),
        },
        { label: 'Status', render: (r) => <PipelineStatusBadge status={r.status} /> },
        {
          label: 'Branch / commit',
          render: (r) => (
            <>
              <Typography variant="body2" fontFamily={MONO}>
                {r.branch || 'Not recorded'} · {r.commitSha?.slice(0, 7) || '—'}
              </Typography>
              <Typography variant="caption" color="text.secondary">
                {r.commitMessage || 'No commit message'}
              </Typography>
            </>
          ),
        },
        { label: 'Environment', render: (r) => <EnvironmentBadge environment={r.environment} /> },
        {
          label: 'Duration',
          render: (r) => (
            <Typography variant="body2" fontFamily={MONO}>
              {formatDuration(r.durationSeconds)}
            </Typography>
          ),
        },
        { label: 'Started', render: (r) => <RelativeTimestamp value={r.startedAt} /> },
      ]}
    />
  );
}
