import { it, expect } from 'vitest';
import { http, HttpResponse, delay } from 'msw';
import { server } from './server';
import { session, envelope } from './fixtures';
import { useAuthStore } from '../store/authStore';
import { request, refreshSession } from '../api/axiosClient';
it('single-flights simultaneous expired requests and retries both with the new token', async () => {
  useAuthStore.getState().setSession({ ...session, accessToken: 'old' });
  let refreshes = 0;
  server.use(
    http.post('*/api/auth/refresh', async () => {
      refreshes++;
      await delay(30);
      return HttpResponse.json(envelope({ ...session, accessToken: 'new' }));
    }),
    http.get('*/api/protected-test', ({ request }) =>
      request.headers.get('authorization') === 'Bearer new'
        ? HttpResponse.json(envelope({ ok: true }))
        : HttpResponse.json({ success: false }, { status: 401 }),
    ),
  );
  const results = await Promise.all([
    request<{ ok: boolean }>({ url: '/protected-test' }),
    request<{ ok: boolean }>({ url: '/protected-test' }),
  ]);
  expect(results).toEqual([{ ok: true }, { ok: true }]);
  expect(refreshes).toBe(1);
});
it('does not restore a session after local logout while refresh is in flight', async () => {
  server.use(
    http.post('*/api/auth/refresh', async () => {
      await delay(30);
      return HttpResponse.json(envelope(session));
    }),
  );
  const promise = refreshSession();
  useAuthStore.getState().clear();
  await expect(promise).rejects.toThrow('Session ended.');
  expect(useAuthStore.getState().token).toBeNull();
});
