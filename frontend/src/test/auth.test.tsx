import { describe, it, expect } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { Routes, Route } from 'react-router-dom';
import { LoginForm } from '../features/auth/LoginForm';
import { RegisterForm } from '../features/auth/RegisterForm';
import { renderWithProviders } from './renderWithProviders';
import { server } from './server';
import { envelope, session } from './fixtures';
import { useAuthStore } from '../store/authStore';
describe('Authentication forms', () => {
  it('validates login and restores the requested route after submit', async () => {
    const user = userEvent.setup();
    renderWithProviders(
      <Routes>
        <Route path="/login" element={<LoginForm />} />
        <Route path="/runs" element={<p>Run destination</p>} />
      </Routes>,
      ['/login?next=%2Fruns'],
    );
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByText('Enter a valid email address.')).toBeVisible();
    await user.type(screen.getByLabelText('Email'), 'test@example.test');
    await user.type(screen.getByLabelText('Password'), 'long-test-password');
    await user.click(screen.getByRole('button', { name: 'Sign in' }));
    expect(await screen.findByText('Run destination')).toBeVisible();
    expect(useAuthStore.getState().token).toBe(session.accessToken);
  });
  it('registration validates confirmation and sends no privileged fields', async () => {
    let body: unknown;
    server.use(
      http.post('*/api/auth/register', async ({ request }) => {
        body = await request.json();
        return HttpResponse.json(envelope(session));
      }),
    );
    const u = userEvent.setup();
    renderWithProviders(
      <Routes>
        <Route path="/" element={<RegisterForm />} />
        <Route path="/dashboard" element={<p>Registered</p>} />
      </Routes>,
    );
    await u.type(screen.getByLabelText('Name'), 'Test person');
    await u.type(screen.getByLabelText('Email'), 'test@example.test');
    await u.type(screen.getByLabelText('Password'), 'long-test-password');
    await u.type(screen.getByLabelText('Confirm password'), 'different');
    await u.click(screen.getByRole('button', { name: 'Create account' }));
    expect(await screen.findByText('Passwords do not match.')).toBeVisible();
    await u.clear(screen.getByLabelText('Confirm password'));
    await u.type(screen.getByLabelText('Confirm password'), 'long-test-password');
    await u.click(screen.getByRole('button', { name: 'Create account' }));
    await waitFor(() =>
      expect(body).toEqual({
        name: 'Test person',
        email: 'test@example.test',
        password: 'long-test-password',
      }),
    );
  });
});
