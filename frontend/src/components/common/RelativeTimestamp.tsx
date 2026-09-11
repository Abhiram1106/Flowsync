import { Tooltip, Typography } from '@mui/material';
import { useEffect, useState } from 'react';
import { absoluteTime, formatRelativeTime } from '../../utils/formatters';
export function RelativeTimestamp({ value }: { value: string | null | undefined }) {
  const [, tick] = useState(0);
  useEffect(() => {
    const id = setInterval(() => tick((n) => n + 1), 60000);
    return () => clearInterval(id);
  }, []);
  return (
    <Tooltip title={absoluteTime(value)}>
      <Typography component="time" dateTime={value || undefined} variant="body2">
        {formatRelativeTime(value)}
      </Typography>
    </Tooltip>
  );
}
