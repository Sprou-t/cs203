import { create } from 'zustand';
import { devtools } from 'zustand/middleware';

export const useTariffStore = create(devtools((set, get) => ({
  // Calculation state
  calculation: {
    product: {
      name: '',
      hsCode: '',
      value: 0,
      weight: 0,
      quantity: 1,
      description: ''
    },
    origin: {
      country: '',
      port: '',
    },
    destination: {
      country: '',
      port: '',
    },
    shipping: {
      method: 'sea',
      insurance: false,
    }
  },
  
  // Results
  results: null,
  loading: false,
  error: null,
  
  // Saved calculations
  savedCalculations: [],
  
  // Actions
  updateCalculation: (section, data) =>
    set((state) => ({
      calculation: {
        ...state.calculation,
        [section]: {
          ...state.calculation[section],
          ...data,
        },
      },
    }), false, 'updateCalculation'),
  
  setResults: (results) => set({ results }, false, 'setResults'),
  setLoading: (loading) => set({ loading }, false, 'setLoading'),
  setError: (error) => set({ error }, false, 'setError'),
  
  resetCalculation: () =>
    set({
      calculation: {
        product: { name: '', hsCode: '', value: 0, weight: 0, quantity: 1, description: '' },
        origin: { country: '', port: '' },
        destination: { country: '', port: '' },
        shipping: { method: 'sea', insurance: false },
      },
      results: null,
      error: null,
    }, false, 'resetCalculation'),
    
  addSavedCalculation: (calculation) =>
    set((state) => ({
      savedCalculations: [...state.savedCalculations, { ...calculation, id: Date.now(), createdAt: new Date() }]
    }), false, 'addSavedCalculation'),
})));

// User store for authentication state
export const useUserStore = create(devtools((set) => ({
  user: null,
  isAuthenticated: false,
  preferences: {
    currency: 'USD',
    units: 'metric'
  },
  
  setUser: (user) => set({ user, isAuthenticated: !!user }, false, 'setUser'),
  logout: () => set({ user: null, isAuthenticated: false }, false, 'logout'),
  updatePreferences: (preferences) => set((state) => ({ 
    preferences: { ...state.preferences, ...preferences } 
  }), false, 'updatePreferences'),
})));
