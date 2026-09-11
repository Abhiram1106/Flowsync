import { it, expect, vi } from 'vitest';
import { screen, waitFor } from '@testing-library/react';
import userEvent from '@testing-library/user-event';
import { http, HttpResponse } from 'msw';
import { ProjectFormDialog } from '../features/projects/ProjectFormDialog';
import { PipelineFormDialog } from '../features/pipelines/PipelineFormDialog';
import { renderWithProviders } from './renderWithProviders';
import { server } from './server';
import { envelope, id, pipelineId } from './fixtures';
it('creates a validated project using only writable metadata', async () => {
  let submitted: unknown;
  server.use(
    http.post('*/api/projects', async ({ request }) => {
      submitted = await request.json();
      return HttpResponse.json(envelope({ id }));
    }),
  );
  const saved = vi.fn();
  const close = vi.fn();
  renderWithProviders(<ProjectFormDialog onClose={close} onSaved={saved} />);
  const u = userEvent.setup();
  await u.click(screen.getByRole('button', { name: 'Save project' }));
  expect(await screen.findByText('Enter a project name.')).toBeVisible();
  await u.type(screen.getByLabelText('Project name'), 'Release services');
  await u.click(screen.getByRole('button', { name: 'Save project' }));
  await waitFor(() => expect(saved).toHaveBeenCalledWith(id));
  expect(submitted).toEqual({
    name: 'Release services',
    description: '',
    repositoryUrl: '',
    isActive: true,
  });
});
it('registers a real pipeline request and does not place one-time credentials in the query cache', async () => {
  let submitted: unknown;
  const credentials = { webhookSecret: 'test-once-secret', ingestToken: 'test-once-token' };
  server.use(
    http.post('*/api/projects/:id/pipelines', async ({ request }) => {
      submitted = await request.json();
      return HttpResponse.json(envelope({ id: pipelineId, ...credentials }));
    }),
  );
  const reveal = vi.fn();
  const { client } = renderWithProviders(
    <PipelineFormDialog projectId={id} onClose={vi.fn()} onCreated={reveal} />,
  );
  const u = userEvent.setup();
  for (const [label, text] of [
    ['Pipeline name', 'Release CI'],
    ['Repository owner', 'example'],
    ['Repository name', 'services'],
    ['Workflow name or file path', '.github/workflows/ci.yml'],
  ])
    await u.type(screen.getByLabelText(label), text);
  await u.click(screen.getByRole('button', { name: 'Save pipeline' }));
  await waitFor(() => expect(reveal).toHaveBeenCalledWith(credentials));
  expect(submitted).toMatchObject({
    name: 'Release CI',
    provider: 'GITHUB_ACTIONS',
    environment: 'DEVELOPMENT',
    isActive: true,
  });
  expect(JSON.stringify(client.getQueryCache().getAll())).not.toContain(credentials.webhookSecret);
});
