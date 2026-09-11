import { it, expect } from 'vitest';
import { screen } from '@testing-library/react';
import { Route, Routes, useLocation } from 'react-router-dom';
import { ProtectedRoute } from '../routes/ProtectedRoute';
import { AdminRoute } from '../routes/AdminRoute';
import { renderWithProviders } from './renderWithProviders';
import { useAuthStore } from '../store/authStore';
import { session } from './fixtures';
function Location() {
  return <p>{useLocation().pathname + useLocation().search}</p>;
}
it('redirects protected navigation with the return destination', () => {
  useAuthStore.getState().clear();
  renderWithProviders(
    <Routes>
      <Route element={<ProtectedRoute />}>
        <Route path="/runs" element={<p>Private</p>} />
      </Route>
      <Route path="/login" element={<Location />} />
    </Routes>,
    ['/runs?status=FAILED'],
  );
  expect(screen.getByText('/login?next=%2Fruns%3Fstatus%3DFAILED')).toBeVisible();
});
it('blocks a USER at the admin route', () => {
  useAuthStore.getState().setSession(session);
  renderWithProviders(
    <Routes>
      <Route element={<AdminRoute />}>
        <Route path="/admin" element={<p>Private admin</p>} />
      </Route>
    </Routes>,
    ['/admin'],
  );
  expect(screen.getByText('403 · Administrator access required')).toBeVisible();
  expect(screen.queryByText('Private admin')).toBeNull();
});
