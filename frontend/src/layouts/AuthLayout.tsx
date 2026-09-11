import { Container, Paper, Typography } from '@mui/material';
import type { ReactNode } from 'react';
export function AuthLayout({ title, children }: { title: string; children: ReactNode }) {
  return (
    <Container maxWidth="sm" sx={{ py: { xs: 4, md: 8 } }}>
      <Paper variant="outlined" sx={{ p: { xs: 3, sm: 5 } }}>
        <Typography component="h1" variant="h2" mb={3}>
          {title}
        </Typography>
        {children}
      </Paper>
    </Container>
  );
}
