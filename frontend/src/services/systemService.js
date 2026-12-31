import apiClient from './apiClient';

export const systemService = {
  async getHealth() {
    const { data } = await apiClient.get('/health');
    return data.data;
  },
};
