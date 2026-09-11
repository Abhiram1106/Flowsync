import { Chip, Stack, Typography } from '@mui/material';
import type { Streak } from '../../types/monitoring';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function FailureStreakChip({ streak }: { streak: Streak }) {
  return (
    <Stack gap={1}>
      <Chip
        color={streak.currentFailureStreak ? 'error' : 'default'}
        variant="outlined"
        label={'FAILED × ' + streak.currentFailureStreak}
        sx={{ alignSelf: 'flex-start' }}
      />
      <Typography variant="body2">Longest streak: {streak.longestFailureStreak}</Typography>
      <Typography variant="caption" color="text.secondary">
        Last successful run
      </Typography>
      <RelativeTimestamp value={streak.lastSuccessAt} />
    </Stack>
  );
}
