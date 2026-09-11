import { navigation, adminNavigation } from '../../routes/routeManifest';
import type { Role } from '../../types/auth';
export function commands(role: Role | undefined) {
  return [
    ...navigation,
    ...(role === 'ADMIN' ? adminNavigation : []),
    { label: 'Your profile', path: '/profile' },
    { label: 'Compare pipelines', path: '/pipelines/compare' },
  ];
}
export function fuzzy(text: string, query: string) {
  let index = 0;
  const normalized = text.toLowerCase();
  for (const character of query.toLowerCase()) {
    index = normalized.indexOf(character, index);
    if (index < 0) return false;
    index++;
  }
  return true;
}
