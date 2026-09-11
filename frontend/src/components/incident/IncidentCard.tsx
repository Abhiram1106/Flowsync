import { Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import type { Incident } from '../../types/operations';
import { EnvironmentBadge } from '../common/StatusBadges';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function IncidentCard({ incident: i }: { incident: Incident }) {
  return (
    <Card>
      <CardContent>
        <Stack direction="row" gap={1} flexWrap="wrap" mb={2}>
          <Chip
            label={i.state.toLowerCase()}
            color={i.state === 'RESOLVED' ? 'success' : 'error'}
            variant="outlined"
          />
          <EnvironmentBadge environment={i.environment} />
        </Stack>
        <Typography variant="h3">{i.title}</Typography>
        <Typography variant="body2" mt={1} color="text.secondary">
          {i.failureCount} failed runs
        </Typography>
        <RelativeTimestamp value={i.latestOccurredAt} />
        <Button component={Link} to={'/incidents/' + i.id} sx={{ mt: 2 }}>
          Investigate incident
        </Button>
      </CardContent>
    </Card>
  );
}
