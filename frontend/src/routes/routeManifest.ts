export const navigation = [
  { label: 'Overview', path: '/dashboard', icon: 'overview' },
  { label: 'Projects', path: '/projects', icon: 'projects' },
  { label: 'Pipelines', path: '/pipelines', icon: 'pipelines' },
  { label: 'Runs', path: '/runs', icon: 'runs' },
  { label: 'Incidents', path: '/incidents', icon: 'incidents' },
  { label: 'Environments', path: '/environments', icon: 'environments' },
  { label: 'Notifications', path: '/notifications', icon: 'notifications' },
  { label: 'Webhooks', path: '/webhooks', icon: 'webhooks' },
  { label: 'Settings', path: '/settings', icon: 'settings' },
] as const;
export const adminNavigation = [
  { label: 'Administration', path: '/admin' },
  { label: 'User accounts', path: '/admin/users' },
  { label: 'Audit logs', path: '/admin/audit-logs' },
  { label: 'System health', path: '/admin/system-health' },
];
