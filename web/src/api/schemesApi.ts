import { apiClient } from './apiClient';

export const schemesApi = {
  async getSchemes() {
    try {
      const res = await apiClient.get('/v1/schemes');
      return res.data.schemes;
    } catch {
      return null;
    }
  },

  async searchSchemes(query: string, language = 'en', userInfo = {}) {
    try {
      const res = await apiClient.post('/v1/schemes/search', {
        query,
        language,
        user_info: userInfo,
      });
      return res.data;
    } catch {
      return null;
    }
  },

  async getSchemeDetail(schemeKey: string) {
    try {
      const res = await apiClient.get(`/v1/schemes/${schemeKey}`);
      return res.data;
    } catch {
      return null;
    }
  },
};
