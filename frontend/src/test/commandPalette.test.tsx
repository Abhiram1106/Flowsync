import { it, expect } from 'vitest';
import { screen } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { Routes, Route } from 'react-router-dom';
import { SearchCommandPalette } from '../features/search/SearchCommandPalette';
import { renderWithProviders } from './renderWithProviders';
import { useAuthStore } from '../store/authStore';
import { session } from './fixtures';
it('opens with Ctrl+K and navigates by keyboard', async () => {
  useAuthStore.getState().setSession(session);
  renderWithProviders(
    <>
      <SearchCommandPalette />
      <Routes>
        <Route path="/projects" element={<p>Projects destination</p>} />
        <Route path="/" element={<p>Start</p>} />
      </Routes>
    </>,
  );
  const u = userEvent.setup();
  await u.keyboard('{Control>}k{/Control}');
  expect(await screen.findByRole('dialog')).toBeVisible();
  await u.type(screen.getByRole('combobox'), 'Projects');
  await u.keyboard('{ArrowDown}{Enter}');
  expect(await screen.findByText('Projects destination')).toBeVisible();
});
