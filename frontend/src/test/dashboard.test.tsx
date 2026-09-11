import { it, expect } from 'vitest';
import { screen } from '@testing-library/react';
import { http, HttpResponse, delay } from 'msw';
import DashboardPage from '../pages/app/DashboardPage';
import { server } from './server';
import { dashboard, envelope } from './fixtures';
import { renderWithProviders } from './renderWithProviders';
import userEvent from '@testing-library/user-event';
it('renders skeletons while loading', async () => {
  server.use(
    http.get('*/api/dashboard/summary', async () => {
      await delay(200);
      return HttpResponse.json(envelope(dashboard));
    }),
  );
  renderWithProviders(<DashboardPage />);
  expect(screen.getByRole('status', { name: 'Loading content' })).toBeVisible();
  await screen.findByText('Recent runs');
});
it('renders a useful empty workspace', async () => {
  server.use(
    http.get('*/api/dashboard/summary', () =>
      HttpResponse.json(envelope({ ...dashboard, totalProjects: 0 })),
    ),
  );
  renderWithProviders(<DashboardPage />);
  expect(await screen.findByText(/No projects yet/)).toBeVisible();
});
it('shows a correlation ID and retries a failed request', async () => {
  let calls = 0;
  server.use(
    http.get('*/api/dashboard/summary', () =>
      ++calls === 1
        ? HttpResponse.json(
            { success: false, message: 'Unavailable', correlationId: 'c-test' },
            { status: 503 },
          )
        : HttpResponse.json(envelope(dashboard)),
    ),
  );
  renderWithProviders(<DashboardPage />);
  expect(await screen.findByText('Reference: c-test')).toBeVisible();
  await userEvent.click(screen.getByRole('button', { name: 'Retry' }));
  expect(await screen.findByText('Recent runs')).toBeVisible();
});
it('renders persisted counts and runs', async () => {
  renderWithProviders(<DashboardPage />);
  expect(await screen.findByText('Recent runs')).toBeVisible();
  expect(screen.getAllByText('#42').length).toBeGreaterThan(0);
});
