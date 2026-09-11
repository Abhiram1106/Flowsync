import { useState } from 'react';
import {
  Alert,
  Button,
  Card,
  CardContent,
  FormControlLabel,
  MenuItem,
  Stack,
  Switch,
  TextField,
  Typography,
} from '@mui/material';
import { useNavigate } from 'react-router-dom';
import { useThemeStore, type ThemeMode } from '../../store/themeStore';
import { useAuth } from '../../hooks/useAuth';
import { PageHeader } from '../../components/common/PageHeader';
import { env } from '../../config/env';
function read(key: string) {
  try {
    return localStorage.getItem(key) !== 'false';
  } catch {
    return true;
  }
}
export default function SettingsPage() {
  const theme = useThemeStore();
  const auth = useAuth();
  const navigate = useNavigate();
  const [live, setLive] = useState(() => read('flowsync.live'));
  const [toasts, setToasts] = useState(() => read('flowsync.alertToasts'));
  const [error, setError] = useState('');
  function preference(key: string, value: boolean) {
    try {
      localStorage.setItem(key, String(value));
      window.dispatchEvent(new Event('flowsync-preferences'));
      setError('');
    } catch {
      setError('Your browser could not save this preference.');
    }
  }
  return (
    <>
      <PageHeader title="Settings" description="Preferences are saved on this browser only." />
      <Card>
        <CardContent>
          <Stack gap={3}>
            <TextField
              select
              label="Appearance"
              value={theme.mode}
              onChange={(e) => theme.setMode(e.target.value as ThemeMode)}
            >
              {['system', 'dark', 'light'].map((m) => (
                <MenuItem key={m} value={m}>
                  {m}
                </MenuItem>
              ))}
            </TextField>
            <FormControlLabel
              label="Connect to real-time alerts"
              control={
                <Switch
                  checked={live}
                  onChange={(_, v) => {
                    setLive(v);
                    preference('flowsync.live', v);
                  }}
                />
              }
            />
            <FormControlLabel
              label="Show important alert toasts"
              control={
                <Switch
                  checked={toasts}
                  onChange={(_, v) => {
                    setToasts(v);
                    preference('flowsync.alertToasts', v);
                  }}
                />
              }
            />
            {error && <Alert severity="warning">{error}</Alert>}
            <Typography variant="h3">Server configuration</Typography>
            <TextField
              label="API server"
              value={env.apiUrl}
              InputProps={{ readOnly: true }}
              helperText="Configured by the operator when the website is built."
            />
            <TextField
              label="Live alert server"
              value={env.wsUrl}
              InputProps={{ readOnly: true }}
            />
            <Typography variant="h3">Privacy & security</Typography>
            <Typography>
              FlowSync stores your profile, project metadata and pipeline events on the configured
              server. Access tokens remain in memory. Signing out clears cached workspace data and
              revokes your session family. Browser preferences contain no credentials.
            </Typography>
            <Alert severity="info">
              No email or Slack delivery is enabled. Notification history remains available even
              when live alerts are disabled.
            </Alert>
            <Typography variant="body2" color="text.secondary">
              FlowSync web 1.0.0 · MIT licensed
            </Typography>
            <Button
              color="error"
              sx={{ alignSelf: 'flex-start' }}
              onClick={() =>
                void auth
                  .logout()
                  .catch(() => undefined)
                  .finally(() => navigate('/login', { replace: true }))
              }
            >
              Sign out
            </Button>
          </Stack>
        </CardContent>
      </Card>
    </>
  );
}
