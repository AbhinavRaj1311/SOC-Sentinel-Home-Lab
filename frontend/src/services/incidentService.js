import apiClient from './apiClient';

export const incidentService = {
  list: async (params = {}) => (await apiClient.get('/incidents', { params })).data.data,
  getById: async (id) => (await apiClient.get(`/incidents/${id}`)).data.data,
  create: async (payload) => (await apiClient.post('/incidents', payload)).data.data,
  update: async (id, payload) => (await apiClient.patch(`/incidents/${id}`, payload)).data.data,
  escalate: async (id, payload) => (await apiClient.post(`/incidents/${id}/escalate`, payload)).data.data,
  close: async (id, resolutionSummary) => (await apiClient.post(`/incidents/${id}/close`, { resolutionSummary })).data.data,
  addNote: async (id, payload) => (await apiClient.post(`/incidents/${id}/notes`, payload)).data.data,
  addEvidence: async (id, payload) => (await apiClient.post(`/incidents/${id}/evidence`, payload)).data.data,
};
