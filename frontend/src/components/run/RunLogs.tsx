import { useState } from 'react';
import { useQuery } from '@tanstack/react-query';
import { Alert, Box, Button, Card, CardContent, Stack, Typography } from '@mui/material';
import { runsApi } from '../../api/runs';
import { DataState } from '../common/DataStates';
import { PageControls } from '../common/ResponsiveDataTable';
import { absoluteTime } from '../../utils/formatters';
import { MONO } from '../../config/constants';
export function RunLogs({ runId }: { runId: string }) {
  const [page, setPage] = useState(0);
  const q = useQuery({
    queryKey: ['runs', 'logs', runId, page],
    queryFn: ({ signal }) => runsApi.logs(runId, { page, size: 20 }, signal),
  });
  return (
    <Stack gap={2}>
      <Alert severity="info">
        These are redacted webhook metadata logs. Full build console output is available on GitHub.
      </Alert>
      <Button onClick={() => void q.refetch()}>Refresh logs</Button>
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No metadata logs have been recorded for this run."
      >
        {q.data?.content.map((log) => (
          <Card key={log.id}>
            <CardContent>
              <Typography variant="caption">
                {log.logLevel} · {absoluteTime(log.createdAt)}
              </Typography>
              <Typography
                sx={{ fontFamily: MONO, whiteSpace: 'pre-wrap', overflowWrap: 'anywhere' }}
              >
                {log.message}
              </Typography>
              {log.rawPayload && (
                <Box component="details" mt={2}>
                  <Box component="summary" sx={{ cursor: 'pointer' }}>
                    Redacted event payload
                  </Box>
                  <Box
                    component="pre"
                    sx={{
                      fontFamily: MONO,
                      whiteSpace: 'pre-wrap',
                      overflowWrap: 'anywhere',
                      fontSize: '0.875rem',
                    }}
                  >
                    {JSON.stringify(log.rawPayload, null, 2)}
                  </Box>
                </Box>
              )}
            </CardContent>
          </Card>
        ))}
      </DataState>
      <PageControls data={q.data} onPage={setPage} />
    </Stack>
  );
}
