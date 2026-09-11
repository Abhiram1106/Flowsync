import { it, expect } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import IncidentDetailPage from '../pages/app/IncidentDetailPage';
import { Routes, Route } from 'react-router-dom';
import { renderWithProviders } from './renderWithProviders';
import { server } from './server';
import { envelope, incident } from './fixtures';
it('acknowledges an incident through its endpoint', async () => {
  let called = false;
  server.use(
    http.get('*/api/incidents/:id', () =>
      HttpResponse.json(envelope({ ...incident, state: called ? 'ACKNOWLEDGED' : 'OPEN' })),
    ),
    http.post('*/api/incidents/:id/acknowledge', () => {
      called = true;
      return HttpResponse.json(envelope({ ...incident, state: 'ACKNOWLEDGED' }));
    }),
  );
  renderWithProviders(
    <Routes>
      <Route path="/incidents/:incidentId" element={<IncidentDetailPage />} />
    </Routes>,
    ['/incidents/' + incident.id],
  );
  await userEvent.click(await screen.findByRole('button', { name: 'Acknowledge' }));
  await waitFor(() => expect(called).toBe(true));
  expect(await screen.findByText('acknowledged')).toBeVisible();
});
