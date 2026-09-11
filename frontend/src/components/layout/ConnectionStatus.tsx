import { Button, Chip, Stack } from '@mui/material';
import { Radio } from 'lucide-react';
import { useWsStore } from '../../store/wsStore';
import { useSocketClient } from '../../features/realtime/WebSocketProvider';
export function ConnectionStatus() {
  const state = useWsStore((s) => s.state);
  const client = useSocketClient();
  return (
    <Stack direction="row" alignItems="center" gap={1}>
      <Chip
        icon={<Radio size={14} />}
        label={state.toLowerCase()}
        variant="outlined"
        color={state === 'LIVE' ? 'success' : 'default'}
      />
      {state === 'OFFLINE' && (
        <Button size="small" onClick={() => client?.reconnect()}>
          Reconnect
        </Button>
      )}
    </Stack>
  );
}
