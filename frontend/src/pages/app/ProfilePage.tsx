import { useQuery } from '@tanstack/react-query';
import { Button, Card, CardContent, Stack, Typography } from '@mui/material';
import { Link, useNavigate } from 'react-router-dom';
import { authApi } from '../../api/auth';
import { useAuth } from '../../hooks/useAuth';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { absoluteTime } from '../../utils/formatters';
export default function ProfilePage() {
  const auth = useAuth();
  const navigate = useNavigate();
  const q = useQuery({ queryKey: ['profile'], queryFn: authApi.me });
  return (
    <>
      <PageHeader title="Your profile" />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
      >
        {q.data && (
          <Card>
            <CardContent>
              <Stack gap={2}>
                {[
                  ['Name', q.data.name],
                  ['Email', q.data.email],
                  ['Role', q.data.role],
                  ['Account', q.data.enabled ? 'Enabled' : 'Disabled'],
                  ['Created', absoluteTime(q.data.createdAt)],
                  ['Last login', absoluteTime(q.data.lastLoginAt)],
                ].map(([label, value]) => (
                  <Stack key={label}>
                    <Typography variant="caption" color="text.secondary">
                      {label}
                    </Typography>
                    <Typography>{value}</Typography>
                  </Stack>
                ))}
              </Stack>
              <Button component={Link} to="/settings" sx={{ mt: 3 }}>
                Account settings
              </Button>
              <Button
                color="error"
                onClick={() =>
                  void auth
                    .logout()
                    .catch(() => undefined)
                    .finally(() => navigate('/login', { replace: true }))
                }
              >
                Sign out
              </Button>
            </CardContent>
          </Card>
        )}
      </DataState>
    </>
  );
}
