import {
  ResponsiveContainer,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  Tooltip,
  Legend,
  CartesianGrid,
} from 'recharts';
import { Box, useTheme } from '@mui/material';
import type { FailureBucket } from '../../types/operations';
export function FailureTrendChart({ data }: { data: FailureBucket[] }) {
  const theme = useTheme();
  return (
    <Box
      sx={{ height: 260, minWidth: 0 }}
      role="img"
      aria-label={
        'Daily run outcomes: ' +
        data
          .map((d) => d.date + ', ' + d.success + ' succeeded, ' + d.failed + ' failed')
          .join('; ')
      }
    >
      <ResponsiveContainer>
        <BarChart data={data}>
          <CartesianGrid stroke={theme.palette.divider} vertical={false} />
          <XAxis
            dataKey="date"
            tickFormatter={(v) => String(v).slice(5)}
            stroke={theme.palette.text.secondary}
          />
          <YAxis allowDecimals={false} stroke={theme.palette.text.secondary} />
          <Tooltip
            contentStyle={{
              background: theme.palette.background.paper,
              color: theme.palette.text.primary,
            }}
          />
          <Legend />
          <Bar
            dataKey="success"
            name="Succeeded"
            fill={theme.palette.success.main}
            isAnimationActive={false}
          />
          <Bar
            dataKey="failed"
            name="Failed"
            fill={theme.palette.error.main}
            isAnimationActive={false}
          />
        </BarChart>
      </ResponsiveContainer>
    </Box>
  );
}
