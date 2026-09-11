import { describe, it, expect } from 'vitest';
import { safeNext, safeExternal } from '../utils/safeNavigation';
import { formatDuration, formatRelativeTime, percent } from '../utils/formatters';
import { alertSchema } from '../features/realtime/WebSocketClient';
import { alert } from './fixtures';
import { registerSchema } from '../features/auth/schemas';
describe('Contract and boundary handling', () => {
  it('rejects unsafe navigation targets', () => {
    expect(safeNext('//evil.test')).toBe('/dashboard');
    expect(safeNext('/\\evil.test')).toBe('/dashboard');
    expect(safeNext('/runs?status=FAILED')).toBe('/runs?status=FAILED');
    expect(safeExternal('javascript:alert(1)')).toBeNull();
  });
  it('formats unavailable values without inventing numbers', () => {
    expect(formatDuration(null)).toBe('Not available');
    expect(formatDuration(125)).toBe('2m 5s');
    expect(percent(null)).toBe('Not enough data');
    expect(formatRelativeTime('not a date')).toBe('Not recorded');
  });
  it('validates live events before cache updates', () => {
    expect(alertSchema.safeParse(alert).success).toBe(true);
    expect(alertSchema.safeParse({ ...alert, status: 'not-a-status' }).success).toBe(false);
    expect(alertSchema.safeParse({ ...alert, durationSeconds: -1 }).success).toBe(false);
  });
  it('rejects a password over the BCrypt UTF-8 byte boundary', () => {
    expect(
      registerSchema.safeParse({
        name: 'Test',
        email: 'test@example.test',
        password: 'é'.repeat(40),
        confirmPassword: 'é'.repeat(40),
      }).success,
    ).toBe(false);
  });
});
