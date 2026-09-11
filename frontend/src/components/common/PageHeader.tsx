import { Stack, Typography, Box } from '@mui/material';
import type { ReactNode } from 'react';
export function PageHeader({
  title,
  description,
  actions,
}: {
  title: string;
  description?: string;
  actions?: ReactNode;
}) {
  return (
    <Stack direction={{ xs: 'column', sm: 'row' }} justifyContent="space-between" gap={2} mb={3}>
      <Box>
        <Typography component="h1" variant="h2">
          {title}
        </Typography>
        {description && (
          <Typography color="text.secondary" mt={1}>
            {description}
          </Typography>
        )}
      </Box>
      <Stack direction="row" gap={1} alignItems="center" flexWrap="wrap">
        {actions}
      </Stack>
    </Stack>
  );
}
