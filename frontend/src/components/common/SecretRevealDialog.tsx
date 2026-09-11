import { useState } from 'react';
import {
  Alert,
  Button,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  Stack,
  TextField,
} from '@mui/material';
import type { Credentials } from '../../types/resources';
export function SecretRevealDialog({
  credentials,
  onClose,
}: {
  credentials: Credentials | null;
  onClose: () => void;
}) {
  const [message, setMessage] = useState('');
  return (
    <Dialog
      open={!!credentials}
      onClose={() => {
        setMessage('');
        onClose();
      }}
      fullWidth
      maxWidth="sm"
      aria-labelledby="secret-title"
    >
      <DialogTitle id="secret-title">Save your pipeline credentials</DialogTitle>
      <DialogContent>
        <Stack gap={2}>
          <Alert severity="warning">
            You will not be able to see these again. Save them in your secret manager. Never commit
            them to a repository.
          </Alert>
          {credentials &&
            (['webhookSecret', 'ingestToken'] as const).map((key) => (
              <Stack key={key} gap={1}>
                <TextField
                  label={
                    key === 'webhookSecret' ? 'GitHub webhook secret' : 'Fallback ingest token'
                  }
                  value={credentials[key]}
                  InputProps={{ readOnly: true }}
                  multiline
                />
                <Button
                  onClick={() => {
                    void navigator.clipboard
                      .writeText(credentials[key])
                      .then(() => setMessage('Copied.'))
                      .catch(() => setMessage('Copy failed. Select and copy the value manually.'));
                  }}
                >
                  Copy {key === 'webhookSecret' ? 'webhook secret' : 'ingest token'}
                </Button>
              </Stack>
            ))}
          {message && <Alert severity="info">{message}</Alert>}
        </Stack>
      </DialogContent>
      <DialogActions>
        <Button
          variant="contained"
          onClick={() => {
            setMessage('');
            onClose();
          }}
        >
          I have saved the credentials
        </Button>
      </DialogActions>
    </Dialog>
  );
}
