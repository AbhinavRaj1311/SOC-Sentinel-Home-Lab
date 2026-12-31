import apiClient from './apiClient';

export const authService = {
  async login(credentials) {
    const { data } = await apiClient.post('/auth/login', credentials);
    return data.data;
  },

  async logout() {
    await apiClient.post('/auth/logout');
  },

  async me() {
    const { data } = await apiClient.get('/auth/me');
    return data.data;
  },

  async updateProfile(payload) {
    const { data } = await apiClient.put('/auth/profile', payload);
    return data.data;
  },

  async changePassword(payload) {
    const { data } = await apiClient.post('/auth/change-password', payload);
    return data;
  },
};
