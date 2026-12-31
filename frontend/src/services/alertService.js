import apiClient from './apiClient';

export const alertService = {
  list: async (params = {}) => (await apiClient.get('/alerts', { params })).data.data,
  getById: async (id) => (await apiClient.get(`/alerts/${id}`)).data.data,
  create: async (payload) => (await apiClient.post('/alerts', payload)).data.data,
  updateStatus: async (id, payload) => (await apiClient.patch(`/alerts/${id}/status`, payload)).data.data,
  assign: async (id, analystId) => (await apiClient.patch(`/alerts/${id}/assign`, { analystId })).data.data,
  updateInvestigation: async (id, payload) => (await apiClient.patch(`/alerts/${id}/investigation`, payload)).data.data,
  addNote: async (id, payload) => (await apiClient.post(`/alerts/${id}/notes`, payload)).data.data,
  addEvidence: async (id, payload) => (await apiClient.post(`/alerts/${id}/evidence`, payload)).data.data,
};
