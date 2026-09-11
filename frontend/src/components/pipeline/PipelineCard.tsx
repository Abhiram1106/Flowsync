import { Card, CardContent, Typography, Stack, Button, Chip } from '@mui/material';
import { Link } from 'react-router-dom';
import type { Pipeline } from '../../types/resources';
import { PipelineStatusBadge, EnvironmentBadge } from '../common/StatusBadges';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function PipelineCard({ pipeline: p }: { pipeline: Pipeline }) {
  return (
    <Card sx={{ height: '100%' }}>
      <CardContent>
        <Stack direction="row" alignItems="center" gap={1} flexWrap="wrap">
          <Typography variant="h3" mr="auto">
            {p.name}
          </Typography>
          {!p.isActive && <Chip label="Disabled" />}
        </Stack>
        <Typography variant="body2" color="text.secondary" my={2} sx={{ overflowWrap: 'anywhere' }}>
          {p.repositoryOwner}/{p.repositoryName} · {p.workflowName}
        </Typography>
        <Stack direction="row" gap={1} flexWrap="wrap">
          <PipelineStatusBadge status={p.latestStatus.status} />
          <EnvironmentBadge environment={p.environment} />
        </Stack>
        <Typography variant="caption" color="text.secondary" component="div" mt={2}>
          Latest run · {p.latestStatus.hasRun ? '' : 'No runs yet'}
        </Typography>
        {p.latestStatus.hasRun && <RelativeTimestamp value={p.latestStatus.startedAt} />}
        <Button component={Link} to={'/pipelines/' + p.id} sx={{ mt: 2 }}>
          Open pipeline
        </Button>
      </CardContent>
    </Card>
  );
}
