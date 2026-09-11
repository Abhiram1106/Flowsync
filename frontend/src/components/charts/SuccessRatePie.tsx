import { PieChart, Pie, Cell, ResponsiveContainer, Tooltip } from 'recharts';
import { Box, Typography, useTheme } from '@mui/material';
export function SuccessRatePie({ success, failed }: { success: number; failed: number }) {
  const theme = useTheme();
  if (success + failed === 0)
    return <Typography color="text.secondary">No success or failure runs yet.</Typography>;
  return (
    <Box sx={{ height: 180 }} role="img" aria-label={success + ' succeeded, ' + failed + ' failed'}>
      <ResponsiveContainer>
        <PieChart>
          <Pie
            data={[
              { name: 'Succeeded', value: success },
              { name: 'Failed', value: failed },
            ]}
            dataKey="value"
            innerRadius={45}
            outerRadius={70}
            isAnimationActive={false}
          >
            <Cell fill={theme.palette.success.main} />
            <Cell fill={theme.palette.error.main} />
          </Pie>
          <Tooltip />
        </PieChart>
      </ResponsiveContainer>
    </Box>
  );
}
