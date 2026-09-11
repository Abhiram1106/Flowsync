import { Card, CardContent, Typography, Stack } from '@mui/material';
import type { Health } from '../../types/monitoring';
import { HealthBandChip } from '../common/StatusBadges';
import { percent } from '../../utils/formatters';
export function HealthScoreCard({ health }: { health: Health }) {
  return (
    <Card>
      <CardContent>
        <Typography variant="h3" mb={2}>
          Pipeline health
        </Typography>
        <Stack direction="row" gap={2} alignItems="center">
          <Typography variant="h2">{health.score ?? 'Not enough runs yet'}</Typography>
          {health.score !== null && <HealthBandChip band={health.band} />}
        </Stack>
        <Typography variant="body2" color="text.secondary" mt={2}>
          {health.sampleSize} qualifying runs · FlowSync internal metric
        </Typography>
        {health.score !== null && (
          <Stack mt={2} gap={1}>
            <Typography variant="body2">
              Success rate: {percent(health.successRate)} × 55
            </Typography>
            <Typography variant="body2">Recent rate: {percent(health.recentRate)} × 25</Typography>
            <Typography variant="body2">Duration factor: {health.durationFactor} × 20</Typography>
            <Typography variant="body2">Failure streak penalty: −{health.streakPenalty}</Typography>
          </Stack>
        )}
      </CardContent>
    </Card>
  );
}
