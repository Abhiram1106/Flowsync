import { Alert } from '@mui/material';
import type { Regression } from '../../types/monitoring';
import { formatDuration } from '../../utils/formatters';
export function DurationRegressionAlert({ regression: r }: { regression: Regression }) {
  return (
    <Alert severity={r.regressed ? 'warning' : 'info'}>
      {!r.available
        ? 'Not enough successful run durations for a baseline.'
        : (r.regressed ? 'Duration regression — ' : 'Duration baseline — ') +
          (r.regressionPct !== null ? r.regressionPct.toFixed(1) + '% change. ' : '') +
          'Current ' +
          formatDuration(r.currentSeconds) +
          ', baseline ' +
          formatDuration(r.baselineSeconds) +
          '.'}
    </Alert>
  );
}
