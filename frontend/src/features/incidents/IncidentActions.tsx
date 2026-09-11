import { useState } from 'react';
import { useMutation, useQueryClient } from '@tanstack/react-query';
import { Button, Stack, TextField } from '@mui/material';
import type { Incident } from '../../types/operations';
import { incidentsApi } from '../../api/incidents';
import { asApiError } from '../../api/axiosClient';
import { ConfirmationDialog } from '../../components/common/ConfirmationDialog';
import { useToast } from '../../components/common/ToastProvider';
export function IncidentActions({ incident: i }: { incident: Incident }) {
  const cache = useQueryClient();
  const toast = useToast();
  const [body, setBody] = useState('');
  const [confirm, setConfirm] = useState(false);
  const mutation = useMutation({
    onMutate: async (action: 'ack' | 'resolve' | 'note') => {
      await cache.cancelQueries({ queryKey: ['incidents', i.id] });
      const previous = cache.getQueryData<Incident>(['incidents', i.id]);
      if (action === 'ack' && previous)
        cache.setQueryData<Incident>(['incidents', i.id], { ...previous, state: 'ACKNOWLEDGED' });
      return previous;
    },
    mutationFn: (action: 'ack' | 'resolve' | 'note') =>
      action === 'ack'
        ? incidentsApi.acknowledge(i.id)
        : action === 'resolve'
          ? incidentsApi.resolve(i.id)
          : incidentsApi.note(i.id, body.trim()),
    onSuccess: async (value) => {
      cache.setQueryData(['incidents', i.id], value);
      await cache.invalidateQueries({ queryKey: ['incidents'] });
      await cache.invalidateQueries({ queryKey: ['dashboard'] });
      setBody('');
      setConfirm(false);
      toast('Incident updated.');
    },
    onError: (e, _action, previous) => {
      if (previous) cache.setQueryData(['incidents', i.id], previous);
      toast(asApiError(e).message, 'error');
    },
  });
  return (
    <Stack gap={2}>
      <Stack direction="row" gap={2}>
        {i.state === 'OPEN' && (
          <Button
            variant="contained"
            disabled={mutation.isPending}
            onClick={() => mutation.mutate('ack')}
          >
            Acknowledge
          </Button>
        )}
        {i.state !== 'RESOLVED' && (
          <Button disabled={mutation.isPending} onClick={() => setConfirm(true)}>
            Resolve manually
          </Button>
        )}
      </Stack>
      <TextField
        label="Investigation note"
        value={body}
        onChange={(e) => setBody(e.target.value)}
        multiline
        minRows={3}
        inputProps={{ maxLength: 2000 }}
        helperText={body.length + '/2000 characters'}
      />
      <Button
        disabled={!body.trim() || mutation.isPending}
        onClick={() => mutation.mutate('note')}
        sx={{ alignSelf: 'flex-start' }}
      >
        Add note
      </Button>
      <ConfirmationDialog
        open={confirm}
        busy={mutation.isPending}
        title={'Resolve ' + i.title + '?'}
        description="This records a manual resolution. Pipeline run statuses remain unchanged."
        onCancel={() => setConfirm(false)}
        onConfirm={() => mutation.mutate('resolve')}
      />
    </Stack>
  );
}
