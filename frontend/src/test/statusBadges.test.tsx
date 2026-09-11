import { it, expect } from 'vitest';
import { screen } from '@testing-library/react';
import { PipelineStatusBadge } from '../components/common/StatusBadges';
import { STATUSES } from '../config/constants';
import { presentStatus } from '../utils/statusPresentation';
import { renderWithProviders } from './renderWithProviders';
it.each(STATUSES)('renders %s with text and an accessible label', (status) => {
  renderWithProviders(<PipelineStatusBadge status={status} />);
  expect(
    screen.getByLabelText('Pipeline ' + presentStatus(status).label.toLowerCase()),
  ).toBeVisible();
  expect(screen.getByText(presentStatus(status).label)).toBeVisible();
});
