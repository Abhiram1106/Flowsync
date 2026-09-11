import { it, expect } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { useLocation } from 'react-router-dom';
import { http, HttpResponse } from 'msw';
import RunsPage from '../pages/app/RunsPage';
import { renderWithProviders } from './renderWithProviders';
import { server } from './server';
import { envelope, page } from './fixtures';
function Location() {
  return <p data-testid="location">{useLocation().search}</p>;
}
it('serializes run status in the URL and sends it to the API', async () => {
  let status: string | null = null;
  server.use(
    http.get('*/api/runs', ({ request }) => {
      status = new URL(request.url).searchParams.get('status');
      return HttpResponse.json(envelope(page([])));
    }),
  );
  renderWithProviders(
    <>
      <RunsPage />
      <Location />
    </>,
  );
  await userEvent.click(screen.getByLabelText('Status'));
  await userEvent.click(screen.getByRole('option', { name: 'failed' }));
  await waitFor(() => expect(status).toBe('FAILED'));
  expect(screen.getByTestId('location')).toHaveTextContent('status=FAILED');
});
