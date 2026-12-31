import apiClient from './apiClient';

export const reportService = {
  list: async (params = {}) => (await apiClient.get('/reports', { params })).data.data,
  getById: async (id) => (await apiClient.get(`/reports/${id}`)).data.data,
  downloadPdf: async (id, incidentNumber) => {
    const response = await apiClient.get(`/reports/${id}/export`, { responseType: 'blob' });
    const blob = new Blob([response.data], { type: 'application/pdf' });
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = `${incidentNumber || `incident-${id}`}-report.pdf`;
    document.body.appendChild(link);
    link.click();
    link.remove();
    window.URL.revokeObjectURL(url);
  },
};
