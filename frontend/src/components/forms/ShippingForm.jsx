import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { useTariffStore } from '../../store';
import { tariffApi } from '../../api/tariff';

const ShippingForm = () => {
  const { calculation, updateCalculation } = useTariffStore();

  // Get countries list
  const { data: countries = [], isLoading: countriesLoading } = useQuery({
    queryKey: ['countries'],
    queryFn: tariffApi.getCountries,
    staleTime: 30 * 60 * 1000, // 30 minutes
  });

  const handleOriginChange = (field, value) => {
    updateCalculation('origin', { [field]: value });
    // Reset port when country changes
    if (field === 'country') {
      updateCalculation('origin', { port: '' });
    }
  };

  const handleDestinationChange = (field, value) => {
    updateCalculation('destination', { [field]: value });
    // Reset port when country changes
    if (field === 'country') {
      updateCalculation('destination', { port: '' });
    }
  };

  const handleShippingChange = (field, value) => {
    updateCalculation('shipping', { [field]: value });
  };

  const getShippingMethodIcon = (method) => {
    switch (method) {
      case 'sea':
        return '🚢';
      case 'air':
        return '✈️';
      case 'land':
        return '🚛';
      default:
        return '📦';
    }
  };

  return (
    <div className="space-y-6">
      {/* Shipping Route */}
      <div className="card">
        <h3 className="text-xl font-semibold mb-6 text-gray-900">Shipping Route</h3>
        
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8">
          {/* Origin */}
          <div className="space-y-4">
            <div className="flex items-center space-x-2 mb-4">
              <div className="w-4 h-4 bg-green-500 rounded-full"></div>
              <h4 className="font-medium text-gray-800 text-lg">Origin</h4>
            </div>
            
            <div className="form-group">
              <label className="form-label">Country *</label>
              <select
                className="input-field"
                value={calculation.origin.country}
                onChange={(e) => handleOriginChange('country', e.target.value)}
                disabled={countriesLoading}
                required
              >
                <option value="">
                  {countriesLoading ? 'Loading countries...' : 'Select origin country'}
                </option>
                {countries.map((country) => (
                  <option key={country.code} value={country.code}>
                    {country.name}
                  </option>
                ))}
              </select>
            </div>
            
            <div className="form-group">
              <label className="form-label">Port/City *</label>
              <input
                type="text"
                className="input-field"
                value={calculation.origin.port}
                onChange={(e) => handleOriginChange('port', e.target.value)}
                placeholder="Enter departure port or city"
                disabled={!calculation.origin.country}
                required
              />
            </div>
          </div>

          {/* Arrow */}
          <div className="lg:hidden flex justify-center items-center py-4">
            <div className="w-8 h-8 bg-primary-100 rounded-full flex items-center justify-center">
              <svg className="w-4 h-4 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 14l-7 7m0 0l-7-7m7 7V3" />
              </svg>
            </div>
          </div>

          {/* Destination */}
          <div className="space-y-4">
            <div className="flex items-center space-x-2 mb-4">
              <div className="w-4 h-4 bg-red-500 rounded-full"></div>
              <h4 className="font-medium text-gray-800 text-lg">Destination</h4>
            </div>
            
            <div className="form-group">
              <label className="form-label">Country *</label>
              <select
                className="input-field"
                value={calculation.destination.country}
                onChange={(e) => handleDestinationChange('country', e.target.value)}
                disabled={countriesLoading}
                required
              >
                <option value="">
                  {countriesLoading ? 'Loading countries...' : 'Select destination country'}
                </option>
                {countries.map((country) => (
                  <option key={country.code} value={country.code}>
                    {country.name}
                  </option>
                ))}
              </select>
            </div>
            
            <div className="form-group">
              <label className="form-label">Port/City *</label>
              <input
                type="text"
                className="input-field"
                value={calculation.destination.port}
                onChange={(e) => handleDestinationChange('port', e.target.value)}
                placeholder="Enter arrival port or city"
                disabled={!calculation.destination.country}
                required
              />
            </div>
          </div>
        </div>
      </div>

      {/* Shipping Options */}
      <div className="card">
        <h3 className="text-xl font-semibold mb-6 text-gray-900">Shipping Options</h3>
        
        <div className="space-y-6">
          {/* Shipping Method */}
          <div className="form-group">
            <label className="form-label">Shipping Method *</label>
            <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 mt-2">
              {[
                { value: 'sea', label: 'Sea Freight', desc: 'Cost-effective for large shipments' },
                { value: 'air', label: 'Air Freight', desc: 'Fast delivery, higher cost' },
                { value: 'land', label: 'Land Transport', desc: 'For neighboring countries' },
              ].map((method) => (
                <label
                  key={method.value}
                  className={`cursor-pointer border rounded-lg p-4 transition-all ${
                    calculation.shipping.method === method.value
                      ? 'border-primary-500 bg-primary-50'
                      : 'border-gray-300 hover:border-gray-400'
                  }`}
                >
                  <input
                    type="radio"
                    name="shippingMethod"
                    value={method.value}
                    checked={calculation.shipping.method === method.value}
                    onChange={(e) => handleShippingChange('method', e.target.value)}
                    className="sr-only"
                  />
                  <div className="text-center">
                    <div className="text-2xl mb-2">{getShippingMethodIcon(method.value)}</div>
                    <div className="font-medium text-gray-900">{method.label}</div>
                    <div className="text-sm text-gray-500 mt-1">{method.desc}</div>
                  </div>
                </label>
              ))}
            </div>
          </div>

          {/* Additional Options */}
          <div className="space-y-4">
            <div className="flex items-center space-x-3">
              <input
                type="checkbox"
                id="insurance"
                className="h-4 w-4 text-primary-600 focus:ring-primary-500 border-gray-300 rounded"
                checked={calculation.shipping.insurance}
                onChange={(e) => handleShippingChange('insurance', e.target.checked)}
              />
              <label htmlFor="insurance" className="text-sm font-medium text-gray-700">
                Include Insurance Coverage
              </label>
            </div>
            
            {calculation.shipping.insurance && (
              <div className="ml-7 p-3 bg-blue-50 rounded-lg">
                <p className="text-sm text-blue-800">
                  Insurance will be calculated as 0.5% of product value for added protection.
                </p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
};

export default ShippingForm;
