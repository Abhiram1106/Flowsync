import { Alert, Box, Button, Skeleton, Stack, Typography } from '@mui/material';
import type { ReactNode } from 'react';
import { asApiError } from '../../api/axiosClient';
export function LoadingSkeleton() {
  return (
    <Stack gap={2} aria-label="Loading content" role="status">
      <Skeleton variant="rounded" height={96} />
      {[1, 2, 3].map((n) => (
        <Skeleton key={n} variant="rounded" height={64} />
      ))}
    </Stack>
  );
}
export function ErrorState({ error, retry }: { error: unknown; retry: () => unknown }) {
  const value = asApiError(error);
  return (
    <Alert
      severity="error"
      action={
        <Button color="inherit" onClick={() => void retry()}>
          Retry
        </Button>
      }
    >
      <Typography>{value.message}</Typography>
      {value.correlationId && (
        <Typography variant="caption">Reference: {value.correlationId}</Typography>
      )}
    </Alert>
  );
}
export function EmptyState({
  title = 'No results',
  description,
  action,
}: {
  title?: string;
  description: string;
  action?: ReactNode;
}) {
  return (
    <Box
      sx={{
        p: { xs: 3, md: 6 },
        border: '1px dashed',
        borderColor: 'divider',
        borderRadius: 2,
        textAlign: 'center',
      }}
    >
      <Typography variant="h3" mb={1}>
        {title}
      </Typography>
      <Typography color="text.secondary" mb={2}>
        {description}
      </Typography>
      {action}
    </Box>
  );
}
export function DataState({
  loading,
  hasData = false,
  error,
  retry,
  empty,
  emptyMessage,
  action,
  children,
}: {
  loading: boolean;
  hasData?: boolean;
  error: unknown;
  retry: () => unknown;
  empty?: boolean;
  emptyMessage?: string;
  action?: ReactNode;
  children: ReactNode;
}) {
  if (loading) return <LoadingSkeleton />;
  if (error && !hasData) return <ErrorState error={error} retry={retry} />;
  if (error && hasData)
    return (
      <Stack gap={2}>
        <Alert severity="warning">
          Stale data · synchronization failed. The values below are the last successfully loaded
          records.
        </Alert>
        <ErrorState error={error} retry={retry} />
        {children}
      </Stack>
    );
  if (empty)
    return (
      <EmptyState
        description={emptyMessage || 'No matching records. Change your filters or try again later.'}
        action={action}
      />
    );
  return <>{children}</>;
}
