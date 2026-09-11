import { Button, Chip, Stack, Tooltip } from '@mui/material';
import type { User } from '../../types/auth';
import { ResponsiveDataTable } from '../common/ResponsiveDataTable';
export function UserTable({
  users,
  currentId,
  busy,
  onChange,
}: {
  users: User[];
  currentId: string;
  busy: boolean;
  onChange: (user: User, action: 'role' | 'status') => void;
}) {
  return (
    <ResponsiveDataTable
      rows={users}
      rowKey={(u) => u.id}
      caption="User accounts"
      columns={[
        { label: 'Name', render: (u) => u.name },
        { label: 'Email', render: (u) => u.email },
        { label: 'Role', render: (u) => <Chip label={u.role} variant="outlined" /> },
        { label: 'Account', render: (u) => (u.enabled ? 'Enabled' : 'Disabled') },
        {
          label: 'Actions',
          render: (u) => (
            <Tooltip
              title={
                u.id === currentId ? 'You cannot change your own role or disable your account.' : ''
              }
            >
              <Stack direction="row" flexWrap="wrap">
                <Button disabled={busy || u.id === currentId} onClick={() => onChange(u, 'role')}>
                  {u.role === 'ADMIN' ? 'Make user' : 'Make admin'}
                </Button>
                <Button
                  color="error"
                  disabled={busy || u.id === currentId}
                  onClick={() => onChange(u, 'status')}
                >
                  {u.enabled ? 'Disable' : 'Enable'}
                </Button>
              </Stack>
            </Tooltip>
          ),
        },
      ]}
    />
  );
}
