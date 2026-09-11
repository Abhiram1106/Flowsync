import { Badge, IconButton } from '@mui/material';
import { Bell } from 'lucide-react';
import { Link } from 'react-router-dom';
import { useQuery } from '@tanstack/react-query';
import { notificationsApi } from '../../api/notifications';
export function NotificationBell() {
  const q = useQuery({
    queryKey: ['notifications', 'unread'],
    queryFn: ({ signal }) => notificationsApi.unread(signal),
    refetchInterval: 60000,
  });
  return (
    <IconButton
      component={Link}
      to="/notifications"
      aria-label={
        q.isError
          ? 'Notifications, count unavailable'
          : 'Notifications, ' + (q.data?.count ?? 0) + ' unread'
      }
    >
      <Badge badgeContent={q.data?.count || 0} color="error">
        <Bell size={21} />
      </Badge>
    </IconButton>
  );
}
