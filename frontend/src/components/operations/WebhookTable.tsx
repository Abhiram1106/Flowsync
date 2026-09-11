import { Button, Chip } from '@mui/material';
import type { Delivery } from '../../types/operations';
import { ResponsiveDataTable } from '../common/ResponsiveDataTable';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function WebhookTable({ rows, onOpen }: { rows: Delivery[]; onOpen: (id: string) => void }) {
  return (
    <ResponsiveDataTable
      rows={rows}
      rowKey={(r) => r.id}
      caption="Webhook delivery metadata"
      columns={[
        {
          label: 'Delivery',
          render: (r) => (
            <Button onClick={() => onOpen(r.id)} sx={{ wordBreak: 'break-all' }}>
              {r.deliveryId || r.id}
            </Button>
          ),
        },
        { label: 'Repository', render: (r) => r.repositoryFullName || 'Unmatched' },
        {
          label: 'Outcome',
          render: (r) => (
            <Chip
              label={r.duplicate ? 'Duplicate' : r.processed ? 'Processed' : 'Not processed'}
              color={r.processed ? 'success' : 'default'}
              variant="outlined"
            />
          ),
        },
        {
          label: 'HTTP / latency',
          render: (r) => r.httpStatus + ' · ' + r.processingDurationMs + ' ms',
        },
        { label: 'Received', render: (r) => <RelativeTimestamp value={r.receivedAt} /> },
      ]}
    />
  );
}
