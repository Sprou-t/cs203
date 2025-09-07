import React, { useState, useEffect } from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTariffStore } from '../../store';
import { tariffApi } from '../../api/tariff';

const ProductForm = () => {
  const { calculation, updateCalculation } = useTariffStore();
  const [hsCodeSearch, setHsCodeSearch] = useState('');
  const [showSuggestions, setShowSuggestions] = useState(false);

  // Query for HS code search
  const { data: hsCodeResults = [], isLoading: hsCodeLoading } = useQuery({
    queryKey: ['hsCodeSearch', hsCodeSearch],
    queryFn: () => tariffApi.searchHSCodes(hsCodeSearch),
    enabled: hsCodeSearch.length > 2,
    staleTime: 5 * 60 * 1000, // 5 minutes
  });

  const handleProductChange = (field, value) => {
    updateCalculation('product', { [field]: value });
  };

  const handleHSCodeSelect = (hsCode, description) => {
    handleProductChange('hsCode', hsCode);
    handleProductChange('name', description);
    setHsCodeSearch('');
    setShowSuggestions(false);
  };

  const handleHSCodeInputChange = (e) => {
    const value = e.target.value;
    setHsCodeSearch(value);
    setShowSuggestions(value.length > 2);
    
    if (value.length >= 6) {
      handleProductChange('hsCode', value);
    }
  };

  // Close suggestions when clicking outside
  useEffect(() => {
    const handleClickOutside = () => setShowSuggestions(false);
    document.addEventListener('click', handleClickOutside);
    return () => document.removeEventListener('click', handleClickOutside);
  }, []);

  return (
    <div className="card">
      <h3 className="text-xl font-semibold mb-6 text-gray-900">Product Information</h3>
      
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Product Name */}
        <div className="form-group">
          <label className="form-label">Product Name *</label>
          <input
            type="text"
            className="input-field"
            value={calculation.product.name}
            onChange={(e) => handleProductChange('name', e.target.value)}
            placeholder="Enter product name"
            required
          />
        </div>

        {/* HS Code with Search */}
        <div className="form-group relative">
          <label className="form-label">HS Code *</label>
          <div className="relative">
            <input
              type="text"
              className="input-field pr-10"
              value={calculation.product.hsCode || hsCodeSearch}
              onChange={handleHSCodeInputChange}
              onFocus={() => setShowSuggestions(hsCodeSearch.length > 2)}
              placeholder="Search or enter HS code"
              required
            />
            
            {hsCodeLoading && (
              <div className="absolute right-3 top-1/2 transform -translate-y-1/2">
                <div className="animate-spin h-4 w-4 border-2 border-primary-500 border-t-transparent rounded-full"></div>
              </div>
            )}
          </div>
          
          {/* HS Code Search Results */}
          {showSuggestions && hsCodeResults.length > 0 && (
            <div className="absolute z-20 w-full mt-1 bg-white border border-gray-300 rounded-lg shadow-lg max-h-60 overflow-y-auto">
              {hsCodeResults.map((item, index) => (
                <button
                  key={`${item.code}-${index}`}
                  type="button"
                  className="w-full px-4 py-3 text-left hover:bg-gray-50 focus:bg-gray-50 focus:outline-none border-b border-gray-100 last:border-b-0"
                  onClick={() => handleHSCodeSelect(item.code, item.description)}
                >
                  <div className="font-medium text-gray-900">{item.code}</div>
                  <div className="text-sm text-gray-600 mt-1">{item.description}</div>
                </button>
              ))}
            </div>
          )}
        </div>

        {/* Product Value */}
        <div className="form-group">
          <label className="form-label">Product Value (USD) *</label>
          <div className="relative">
            <span className="absolute left-3 top-1/2 transform -translate-y-1/2 text-gray-500">$</span>
            <input
              type="number"
              className="input-field pl-8"
              value={calculation.product.value || ''}
              onChange={(e) => handleProductChange('value', parseFloat(e.target.value) || 0)}
              placeholder="0.00"
              min="0"
              step="0.01"
              required
            />
          </div>
        </div>

        {/* Weight */}
        <div className="form-group">
          <label className="form-label">Weight (kg) *</label>
          <input
            type="number"
            className="input-field"
            value={calculation.product.weight || ''}
            onChange={(e) => handleProductChange('weight', parseFloat(e.target.value) || 0)}
            placeholder="0.00"
            min="0"
            step="0.01"
            required
          />
        </div>

        {/* Quantity */}
        <div className="form-group">
          <label className="form-label">Quantity</label>
          <input
            type="number"
            className="input-field"
            value={calculation.product.quantity}
            onChange={(e) => handleProductChange('quantity', parseInt(e.target.value) || 1)}
            placeholder="1"
            min="1"
          />
        </div>

        {/* Description */}
        <div className="form-group">
          <label className="form-label">Description (Optional)</label>
          <textarea
            className="input-field resize-none"
            rows="3"
            value={calculation.product.description}
            onChange={(e) => handleProductChange('description', e.target.value)}
            placeholder="Additional product details..."
          />
        </div>
      </div>
    </div>
  );
};

export default ProductForm;
