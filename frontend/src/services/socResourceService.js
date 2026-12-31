import apiClient from './apiClient';

export const socResourceService = {
  listEndpoints: async (params = {}) => (await apiClient.get('/endpoints', { params })).data.data,
  getEndpoint: async (id) => (await apiClient.get(`/endpoints/${id}`)).data.data,
  listRules: async (params = {}) => (await apiClient.get('/detection-rules', { params })).data.data,
  updateRule: async (id, payload) => (await apiClient.patch(`/detection-rules/${id}`, payload)).data.data,
  listAuditLogs: async (params = {}) => (await apiClient.get('/audit-logs', { params })).data.data,
  listUsers: async (params = {}) => (await apiClient.get('/users', { params })).data.data,
  listAnalysts: async () => (await apiClient.get('/users/analysts')).data.data,
  createUser: async (payload) => (await apiClient.post('/users', payload)).data.data,
  updateUser: async (id, payload) => (await apiClient.put(`/users/${id}`, payload)).data.data,
  deactivateUser: async (id) => (await apiClient.delete(`/users/${id}`)).data,
  getWazuhStatus: async () => (await apiClient.get('/wazuh/status')).data.data,
};
