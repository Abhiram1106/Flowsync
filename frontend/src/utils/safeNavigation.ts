export function safeNext(value: string | null) {
  return value &&
    value.startsWith('/') &&
    !value.startsWith('//') &&
    !value.includes('\\') &&
    !Array.from(value).some((c) => c.charCodeAt(0) <= 32) &&
    !/^\/(login|register)(\?|$)/.test(value)
    ? value
    : '/dashboard';
}
export function safeExternal(value: string | null | undefined) {
  try {
    const url = new URL(value || '');
    return url.protocol === 'https:' ? url.href : null;
  } catch {
    return null;
  }
}
export function resourceLink(value: {
  incidentId?: string | null;
  pipelineId?: string | null;
  runId?: string | null;
  projectId?: string | null;
}) {
  if (value.incidentId) return '/incidents/' + encodeURIComponent(value.incidentId);
  if (value.pipelineId && value.runId)
    return (
      '/pipelines/' +
      encodeURIComponent(value.pipelineId) +
      '/runs/' +
      encodeURIComponent(value.runId)
    );
  if (value.pipelineId) return '/pipelines/' + encodeURIComponent(value.pipelineId);
  if (value.projectId) return '/projects/' + encodeURIComponent(value.projectId);
  return '/dashboard';
}
