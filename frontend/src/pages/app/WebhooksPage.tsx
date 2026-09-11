import { useQuery } from '@tanstack/react-query';
import {
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Stack,
  Typography,
  TextField,
} from '@mui/material';
import { operationsApi } from '../../api/operations';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { WebhookTable } from '../../components/operations/WebhookTable';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { absoluteTime } from '../../utils/formatters';
export default function WebhooksPage() {
  const f = useQueryParamFilters();
  const q = useQuery({
    queryKey: ['deliveries', 'list', f.values.pipelineId, f.page],
    queryFn: ({ signal }) =>
      operationsApi.deliveries({ pipelineId: f.values.pipelineId, page: f.page, size: 20 }, signal),
  });
  const d = useQuery({
    queryKey: ['deliveries', f.values.deliveryId],
    queryFn: ({ signal }) => operationsApi.delivery(f.values.deliveryId, signal),
    enabled: !!f.values.deliveryId,
  });
  return (
    <>
      <PageHeader
        title="Webhook deliveries"
        description="Inspect verification and processing outcomes. Secrets and raw signatures are never shown."
        actions={<Button onClick={() => void q.refetch()}>Refresh</Button>}
      />
      <TextField
        label="Filter by pipeline ID"
        value={f.values.pipelineId || ''}
        onChange={(e) => f.set('pipelineId', e.target.value)}
        sx={{ mb: 3 }}
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No accessible webhook deliveries match. Configure a workflow and send its first event."
      >
        {q.data && <WebhookTable rows={q.data.content} onOpen={(id) => f.set('deliveryId', id)} />}
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
      <Dialog
        open={!!f.values.deliveryId}
        onClose={() => f.set('deliveryId', '')}
        fullWidth
        maxWidth="sm"
        aria-labelledby="delivery-title"
      >
        <DialogTitle id="delivery-title">Delivery details</DialogTitle>
        <DialogContent>
          <DataState
            loading={d.isPending}
            hasData={d.data !== undefined}
            error={d.error}
            retry={d.refetch}
          >
            {d.data && (
              <Stack gap={2}>
                {Object.entries(d.data).map(([key, value]) => (
                  <Stack key={key}>
                    <Typography variant="caption" color="text.secondary">
                      {key}
                    </Typography>
                    <Typography sx={{ overflowWrap: 'anywhere' }}>
                      {key.endsWith('At')
                        ? absoluteTime(String(value))
                        : value === null
                          ? 'Not recorded'
                          : String(value)}
                    </Typography>
                  </Stack>
                ))}
              </Stack>
            )}
          </DataState>
        </DialogContent>
        <DialogActions>
          <Button onClick={() => f.set('deliveryId', '')}>Close</Button>
        </DialogActions>
      </Dialog>
    </>
  );
}
