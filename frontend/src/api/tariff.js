import { apiClient } from './client';

export const tariffApi = {
  // Calculate tariff - calls your Spring Boot backend
  calculateTariff: async (calculationData) => {
    try {
      const response = await apiClient.post('/tariffs/calculate', calculationData);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // Search HS codes
  searchHSCodes: async (query) => {
    try {
      const response = await apiClient.get(`/tariffs/hs-codes/search`, {
        params: { q: query, limit: 10 }
      });
      return response.data;
    } catch (error) {
      // Mock data for development
      return [
        { code: '123456', description: 'Electronic components' },
        { code: '789012', description: 'Textile products' },
        { code: '345678', description: 'Machinery parts' },
      ].filter(item => 
        item.description.toLowerCase().includes(query.toLowerCase()) ||
        item.code.includes(query)
      );
    }
  },

  // Get shipping costs
  getShippingCosts: async (shippingData) => {
    try {
      const response = await apiClient.post('/shipping/calculate', shippingData);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // Save calculation
  saveCalculation: async (calculationData) => {
    try {
      const response = await apiClient.post('/calculations', calculationData);
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // Get user's saved calculations
  getSavedCalculations: async () => {
    try {
      const response = await apiClient.get('/calculations');
      return response.data;
    } catch (error) {
      throw error;
    }
  },

  // Get country list
  getCountries: async () => {
    try {
      const response = await apiClient.get('/countries');
      return response.data;
    } catch (error) {
      // Fallback mock data
      return [
        { code: 'US', name: 'United States' },
        { code: 'CN', name: 'China' },
        { code: 'JP', name: 'Japan' },
        { code: 'DE', name: 'Germany' },
        { code: 'UK', name: 'United Kingdom' },
        { code: 'SG', name: 'Singapore' },
        { code: 'MY', name: 'Malaysia' },
        { code: 'TH', name: 'Thailand' },
        { code: 'VN', name: 'Vietnam' },
        { code: 'IN', name: 'India' },
      ];
    }
  },
};
