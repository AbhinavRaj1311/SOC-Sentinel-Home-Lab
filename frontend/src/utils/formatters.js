import { ROLE_LABELS } from '../constants/roles';

export function formatRoleLabel(role) {
  return ROLE_LABELS[role] || role;
}

export function formatTimestamp(value) {
  if (!value) return '—';
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return '—';
  return date.toLocaleString(undefined, {
    year: 'numeric',
    month: 'short',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  });
}

export function extractApiErrorMessage(error, fallback = 'An unexpected error occurred.') {
  if (error?.response?.data?.message) {
    return error.response.data.message;
  }
  if (error?.message === 'Network Error') {
    return 'Unable to reach SOC Sentinel API server. Verify the backend is running on port 8080.';
  }
  return fallback;
}
