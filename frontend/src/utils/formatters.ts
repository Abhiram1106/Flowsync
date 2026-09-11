import { formatDistanceToNowStrict, isValid, parseISO } from 'date-fns';
export function formatDuration(seconds: number | null | undefined) {
  if (seconds == null || !Number.isFinite(seconds) || seconds < 0) return 'Not available';
  const s = Math.floor(seconds);
  return s >= 3600
    ? Math.floor(s / 3600) + 'h ' + Math.floor((s % 3600) / 60) + 'm'
    : s >= 60
      ? Math.floor(s / 60) + 'm ' + (s % 60) + 's'
      : s + 's';
}
export function formatRelativeTime(value: string | null | undefined) {
  if (!value) return 'Not recorded';
  const date = parseISO(value);
  return isValid(date) ? formatDistanceToNowStrict(date, { addSuffix: true }) : 'Not recorded';
}
export function absoluteTime(value: string | null | undefined) {
  if (!value) return 'Not recorded';
  const date = parseISO(value);
  return isValid(date)
    ? date.toISOString().replace('T', ' ').replace('.000Z', ' UTC')
    : 'Not recorded';
}
export function percent(value: number | null | undefined) {
  return value == null || !Number.isFinite(value)
    ? 'Not enough data'
    : (value * 100).toFixed(1) + '%';
}
