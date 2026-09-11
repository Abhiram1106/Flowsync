import { useState } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { operationsApi } from '../../api/operations';
import { PageHeader } from '../../components/common/PageHeader';
import { DataState } from '../../components/common/DataStates';
import { PageControls } from '../../components/common/ResponsiveDataTable';
import { ConfirmationDialog } from '../../components/common/ConfirmationDialog';
import { UserTable } from '../../components/operations/UserTable';
import { useQueryParamFilters } from '../../hooks/useQueryParamFilters';
import { useAuthStore } from '../../store/authStore';
import { useToast } from '../../components/common/ToastProvider';
import { asApiError } from '../../api/axiosClient';
import type { User } from '../../types/auth';
export default function AdminUsersPage() {
  const f = useQueryParamFilters();
  const cache = useQueryClient();
  const toast = useToast();
  const user = useAuthStore((s) => s.user);
  const [change, setChange] = useState<{ user: User; action: 'role' | 'status' } | null>(null);
  const q = useQuery({
    queryKey: ['users', f.page],
    queryFn: ({ signal }) => operationsApi.users({ page: f.page, size: 20 }, signal),
  });
  const m = useMutation({
    mutationFn: async () => {
      if (!change) return;
      return change.action === 'role'
        ? operationsApi.role(change.user.id, change.user.role === 'ADMIN' ? 'USER' : 'ADMIN')
        : operationsApi.status(change.user.id, !change.user.enabled);
    },
    onSuccess: async () => {
      setChange(null);
      await cache.invalidateQueries({ queryKey: ['users'] });
      toast('Account updated.');
    },
    onError: (e) => toast(asApiError(e).message, 'error'),
  });
  return (
    <>
      <PageHeader
        title="User accounts"
        description="Role and status changes revoke the affected user’s current sessions."
      />
      <DataState
        loading={q.isPending}
        hasData={q.data !== undefined}
        error={q.error}
        retry={q.refetch}
        empty={q.data?.content.length === 0}
        emptyMessage="No accounts found."
      >
        {q.data && (
          <UserTable
            users={q.data.content}
            currentId={user?.id || ''}
            busy={m.isPending}
            onChange={(user, action) => setChange({ user, action })}
          />
        )}
      </DataState>
      <PageControls data={q.data} onPage={(p) => f.set('page', String(p))} />
      <ConfirmationDialog
        open={!!change}
        busy={m.isPending}
        title={'Change account ' + (change?.user.name || '') + '?'}
        description={
          change?.action === 'role'
            ? 'This changes the account role and revokes its current sessions. The last enabled administrator cannot be demoted.'
            : 'This changes account availability and revokes its current sessions.'
        }
        onCancel={() => setChange(null)}
        onConfirm={() => m.mutate()}
      />
    </>
  );
}
