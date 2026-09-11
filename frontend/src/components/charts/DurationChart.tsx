import { ResponsiveContainer, LineChart, Line, XAxis, YAxis, Tooltip } from 'recharts';
import { Box, useTheme } from '@mui/material';
import type { Run } from '../../types/monitoring';
export function DurationChart({ runs }: { runs: Run[] }) {
  const theme = useTheme();
  const data = runs
    .filter((r) => r.durationSeconds !== null)
    .slice()
    .reverse()
    .map((r) => ({ run: r.externalRunId, seconds: r.durationSeconds }));
  return (
    <Box
      sx={{ height: 220, minWidth: 0 }}
      role="img"
      aria-label={
        'Recorded durations: ' +
        data.map((d) => 'run ' + d.run + ' ' + d.seconds + ' seconds').join(', ')
      }
    >
      <ResponsiveContainer>
        <LineChart data={data}>
          <XAxis dataKey="run" stroke={theme.palette.text.secondary} />
          <YAxis stroke={theme.palette.text.secondary} />
          <Tooltip contentStyle={{ background: theme.palette.background.paper }} />
          <Line
            dataKey="seconds"
            stroke={theme.palette.primary.main}
            dot={false}
            isAnimationActive={false}
          />
        </LineChart>
      </ResponsiveContainer>
    </Box>
  );
}
