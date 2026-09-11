import { Typography } from '@mui/material';
import type { AuditLog } from '../../types/operations';
import { ResponsiveDataTable } from '../common/ResponsiveDataTable';
import { RelativeTimestamp } from '../common/RelativeTimestamp';
export function AuditLogTable({ rows }: { rows: AuditLog[] }) {
  return (
    <ResponsiveDataTable
      rows={rows}
      rowKey={(r) => r.id}
      caption="Administrative audit trail"
      columns={[
        { label: 'Actor', render: (r) => r.actorEmail || 'System' },
        { label: 'Action', render: (r) => r.action },
        {
          label: 'Resource',
          render: (r) => (
            <>
              {r.resourceType}
              <Typography variant="caption" display="block">
                {r.resourceId || '—'}
              </Typography>
            </>
          ),
        },
        {
          label: 'Outcome / reference',
          render: (r) => (
            <>
              {r.outcome}
              <Typography variant="caption" display="block">
                {r.correlationId || '—'}
              </Typography>
            </>
          ),
        },
        { label: 'When', render: (r) => <RelativeTimestamp value={r.createdAt} /> },
        {
          label: 'Metadata',
          render: (r) => (
            <details>
              <summary>Inspect</summary>
              <pre style={{ whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}>
                {JSON.stringify(
                  { ipAddress: r.ipAddress, userAgent: r.userAgent, metadata: r.metadata },
                  null,
                  2,
                )}
              </pre>
            </details>
          ),
        },
      ]}
    />
  );
}
