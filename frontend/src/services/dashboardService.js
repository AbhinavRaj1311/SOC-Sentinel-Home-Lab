import apiClient from './apiClient';

export const dashboardService = {
  getSummary: async () => (await apiClient.get('/dashboard/summary')).data.data,
  getBreakdown: async () => (await apiClient.get('/dashboard/alerts-by-severity')).data.data,
  getTrends: async (days = 7) => (await apiClient.get('/dashboard/alert-trends', { params: { days } })).data.data,
  getRecentActivity: async () => (await apiClient.get('/dashboard/recent-activity')).data.data,
};
