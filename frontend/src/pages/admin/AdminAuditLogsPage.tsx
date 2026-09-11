import { useQuery } from '@tanstack/react-query';
import { Stack, TextField, Button } from '@mui/material';
import { operationsApi } from '../../api/operations';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { DateRangePicker } from '../../components/common/DateRangePicker';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { AuditLogTable } from '../../components/operations/AuditLogTable';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
export default function AdminAuditLogsPage() {
  const f = useQueryParamFilters();
  const q = useQuery({
    queryKey: ['audit', f.values],
    queryFn: ({ signal }) =>
      operationsApi.audit(
        {
          actorId: f.values.actorId,
          action: f.values.action,
          resourceType: f.values.resourceType,
          from: f.values.from,
          to: f.values.to,
          page: f.page,
          size: 20,
        },
        signal,
      ),
  });
  return (
    <>
      <PageHeader
        title="Audit trail"
        description="Recorded actions, actors and outcomes."
        actions={<Button onClick={() => void q.refetch()}>Refresh</Button>}
      />
      <Stack direction={{ xs: 'column', sm: 'row' }} gap={2} mb={2}>
        {['actorId', 'action', 'resourceType'].map((key) => (
          <TextField
            key={key}
            label={
              { actorId: 'Actor ID', action: 'Action enum', resourceType: 'Resource type' }[key]
            }
            value={f.values[key] || ''}
            onChange={(e) => f.set(key, e.target.value)}
          />
        ))}
      </Stack>
      <DateRangePicker values={f.values} set={f.set} />
      {Object.keys(f.values).length > 0 && <Button onClick={f.clear}>Clear filters</Button>}
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No audit entries match these filters."
      >
        {q.data && <AuditLogTable rows={q.data.content} />}
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
    </>
  );
}
