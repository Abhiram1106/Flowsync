import { http, HttpResponse } from 'msw';
import { envelope, page, session, user, dashboard, incident, notification, run } from './fixtures';
export const handlers = [
  http.get('*/api/pipelines', () => HttpResponse.json(envelope(page([])))),
  http.post('*/api/auth/login', () => HttpResponse.json(envelope(session))),
  http.post('*/api/auth/register', () => HttpResponse.json(envelope(session), { status: 201 })),
  http.post('*/api/auth/refresh', () => HttpResponse.json(envelope(session))),
  http.get('*/api/auth/me', () => HttpResponse.json(envelope(user))),
  http.get('*/api/projects', () => HttpResponse.json(envelope(page([])))),
  http.get('*/api/dashboard/summary', () => HttpResponse.json(envelope(dashboard))),
  http.get('*/api/dashboard/failure-trend', () => HttpResponse.json(envelope([]))),
  http.get('*/api/runs', () => HttpResponse.json(envelope(page([run])))),
  http.get('*/api/notifications', () => HttpResponse.json(envelope(page([notification])))),
  http.get('*/api/notifications/unread-count', () => HttpResponse.json(envelope({ count: 1 }))),
  http.patch('*/api/notifications/:id/read', () =>
    HttpResponse.json(envelope({ ...notification, read: true })),
  ),
  http.get('*/api/incidents/:id', () => HttpResponse.json(envelope(incident))),
  http.post('*/api/incidents/:id/acknowledge', () =>
    HttpResponse.json(envelope({ ...incident, state: 'ACKNOWLEDGED' })),
  ),
  http.get('*/api/search', () =>
    HttpResponse.json(envelope({ projects: [], pipelines: [], runs: [], incidents: [] })),
  ),
];
