import { it, expect } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import NotificationsPage from '../pages/app/NotificationsPage';
import { NotificationBell } from '../components/layout/NotificationBell';
import { renderWithProviders } from './renderWithProviders';
import { server } from './server';
import { envelope, page, notification } from './fixtures';
it('mark read updates the notification and unread badge', async () => {
  let read = false;
  server.use(
    http.get('*/api/notifications', () =>
      HttpResponse.json(envelope(page([{ ...notification, read }]))),
    ),
    http.get('*/api/notifications/unread-count', () =>
      HttpResponse.json(envelope({ count: read ? 0 : 1 })),
    ),
    http.patch('*/api/notifications/:id/read', () => {
      read = true;
      return HttpResponse.json(envelope({ ...notification, read }));
    }),
  );
  renderWithProviders(
    <>
      <NotificationBell />
      <NotificationsPage />
    </>,
  );
  expect(await screen.findByLabelText('Notifications, 1 unread')).toBeVisible();
  await userEvent.click(await screen.findByRole('button', { name: 'Mark read' }));
  await waitFor(() => expect(screen.getByLabelText('Notifications, 0 unread')).toBeVisible());
});
