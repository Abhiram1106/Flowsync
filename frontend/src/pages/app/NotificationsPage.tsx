import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { Alert, Button, Card, CardContent, Chip, Stack, Typography } from '@mui/material';
import { Link } from 'react-router-dom';
import { notificationsApi } from '../../api/notifications';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { FilterBar } from '../../components/common/FilterBar';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { RelativeTimestamp } from '../../components/common/RelativeTimestamp';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { useToast } from '../../components/common/ToastProvider';
import { resourceLink } from '../../utils/safeNavigation';
import { asApiError } from '../../api/axiosClient';
import type { Page } from '../../types/api';
import type { Notification } from '../../types/operations';
export default function NotificationsPage() {
  const f = useQueryParamFilters();
  const cache = useQueryClient();
  const toast = useToast();
  const q = useQuery({
    queryKey: ['notifications', 'list', f.values],
    queryFn: ({ signal }) =>
      notificationsApi.list(
        {
          read: f.values.read,
          severity: f.values.severity,
          type: f.values.type,
          page: f.page,
          size: 20,
        },
        signal,
      ),
  });
  const mutation = useMutation({
    mutationFn: (id: string) =>
      id === 'all' ? notificationsApi.readAll() : notificationsApi.read(id),
    onMutate: async (id) => {
      await cache.cancelQueries({ queryKey: ['notifications'] });
      const snapshots = cache.getQueriesData({ queryKey: ['notifications'] });
      const row = q.data?.content.find((n) => n.id === id);
      cache.setQueriesData<Page<Notification>>({ queryKey: ['notifications', 'list'] }, (old) =>
        old
          ? {
              ...old,
              content: old.content.map((n) =>
                id === 'all' || n.id === id ? { ...n, read: true } : n,
              ),
            }
          : old,
      );
      cache.setQueryData<{ count: number }>(['notifications', 'unread'], (old) =>
        old
          ? { count: id === 'all' ? 0 : Math.max(0, old.count - (row && !row.read ? 1 : 0)) }
          : old,
      );
      return snapshots;
    },
    onError: (e, _id, snapshots) => {
      snapshots?.forEach(([key, value]) => cache.setQueryData<unknown>(key, value));
      toast(asApiError(e).message, 'error');
    },
    onSettled: () => cache.invalidateQueries({ queryKey: ['notifications'] }),
  });
  return (
    <>
      <PageHeader
        title="Notifications"
        description="Your persisted pipeline and incident alerts."
        actions={
          <>
            <Button onClick={() => void q.refetch()}>Refresh</Button>
            <Button disabled={mutation.isPending} onClick={() => mutation.mutate('all')}>
              Mark all read
            </Button>
          </>
        }
      />
      <FilterBar
        {...f}
        search={false}
        filters={[
          { name: 'read', label: 'Read status', options: ['false', 'true'] },
          { name: 'severity', label: 'Severity', options: ['INFO', 'WARNING', 'CRITICAL'] },
          {
            name: 'type',
            label: 'Event type',
            options: [
              'PIPELINE_RUN_STARTED',
              'PIPELINE_RUN_COMPLETED',
              'PIPELINE_RECOVERED',
              'INCIDENT_CREATED',
              'INCIDENT_RESOLVED',
              'LONG_RUNNING_DETECTED',
            ],
          },
        ]}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No notifications match. Important pipeline events will appear here."
        action={<Button onClick={f.clear}>Clear filters</Button>}
      >
        <Stack gap={2}>
          {q.data?.content.map((n) => (
            <Card
              key={n.id}
              sx={{
                borderLeftWidth: n.read ? 1 : 4,
                borderLeftColor: n.read ? 'divider' : 'primary.main',
              }}
            >
              <CardContent>
                <Stack direction="row" gap={1} flexWrap="wrap" mb={1}>
                  <Chip
                    label={n.severity.toLowerCase()}
                    variant="outlined"
                    color={
                      n.severity === 'CRITICAL'
                        ? 'error'
                        : n.severity === 'WARNING'
                          ? 'warning'
                          : 'info'
                    }
                  />
                  <Chip label={n.read ? 'Read' : 'Unread'} variant="outlined" />
                </Stack>
                <Typography variant="h3">{n.title}</Typography>
                <Typography my={1}>{n.message}</Typography>
                <RelativeTimestamp value={n.createdAt} />
                <Button component={Link} to={resourceLink(n)}>
                  Inspect event
                </Button>
                {!n.read && (
                  <Button disabled={mutation.isPending} onClick={() => mutation.mutate(n.id)}>
                    Mark read
                  </Button>
                )}
              </CardContent>
            </Card>
          ))}
        </Stack>
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
      <Alert severity="info" sx={{ mt: 3 }}>
        Notifications are stored in FlowSync. This installation does not send email or Slack
        messages.
      </Alert>
    </>
  );
}
