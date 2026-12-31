import { describe, expect, it } from 'vitest';
import { extractApiErrorMessage, formatRoleLabel } from '../utils/formatters';

describe('formatters', () => {
  it('formats known SOC roles into readable labels', () => {
    expect(formatRoleLabel('SUPER_ADMIN')).toBe('Super Admin');
    expect(formatRoleLabel('SOC_ANALYST_L1')).toBe('SOC Analyst L1');
    expect(formatRoleLabel('SOC_ANALYST_L2')).toBe('SOC Analyst L2');
    expect(formatRoleLabel('SOC_ANALYST_L3')).toBe('SOC Analyst L3');
  });

  it('extracts backend ApiResponse error message', () => {
    const error = { response: { data: { message: 'Invalid username or password.' } } };
    expect(extractApiErrorMessage(error)).toBe('Invalid username or password.');
  });

  it('provides a clear message on network failure', () => {
    expect(extractApiErrorMessage({ message: 'Network Error' })).toContain('port 8080');
  });
});
