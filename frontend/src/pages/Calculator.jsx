import React, { useState } from 'react';
import { useMutation } from '@tanstack/react-query';
import { useTariffStore } from '../store';
import { tariffApi } from '../api/tariff';
import ProductForm from '../components/forms/ProductForm';
import ShippingForm from '../components/forms/ShippingForm';
import ResultsDisplay from '../components/common/ResultsDisplay';
import { useAuth } from '@clerk/clerk-react';

const Calculator = () => {
  const { isSignedIn } = useAuth();
  const { 
    calculation, 
    results, 
    loading, 
    error, 
    setResults, 
    setLoading, 
    setError, 
    resetCalculation,
    addSavedCalculation
  } = useTariffStore();
  
  const [activeStep, setActiveStep] = useState(1);

  // Calculate mutation
  const calculateMutation = useMutation({
    mutationFn: tariffApi.calculateTariff,
    onMutate: () => {
      setLoading(true);
      setError(null);
    },
    onSuccess: (data) => {
      setResults(data);
      setLoading(false);
    },
    onError: (error) => {
      // Mock calculation for demo when API is not available
      console.log('API not available, using mock calculation:', error);
      const mockResults = {
        productValue: calculation.product.value,
        shippingCost: calculateShippingCost(),
        insurance: calculation.shipping.insurance ? calculation.product.value * 0.005 : 0,
        dutyAmount: calculation.product.value * 0.1, // 10% duty rate
        additionalFees: 25, // Processing fees
        tariffRate: 10,
        totalCost: 0,
        notes: [
          'Calculation based on standard tariff rates',
          'Actual rates may vary based on trade agreements',
          'Additional documentation fees may apply'
        ]
      };
      
      // Calculate total cost
      mockResults.totalCost = 
        mockResults.productValue + 
        mockResults.shippingCost + 
        mockResults.insurance + 
        mockResults.dutyAmount + 
        mockResults.additionalFees;
        
      setResults(mockResults);
      setLoading(false);
    },
  });

  // Save calculation mutation
  const saveMutation = useMutation({
    mutationFn: tariffApi.saveCalculation,
    onSuccess: () => {
      alert('Calculation saved successfully!');
      addSavedCalculation({ ...calculation, results });
    },
    onError: (error) => {
      // Fallback to local storage
      addSavedCalculation({ ...calculation, results });
      alert('Calculation saved locally!');
    },
  });

  const calculateShippingCost = () => {
    const { weight } = calculation.product;
    const { method } = calculation.shipping;
    
    const baseCost = weight * (method === 'air' ? 8 : method === 'land' ? 3 : 2);
    const distance = 1000; // Mock distance
    const distanceCost = distance * 0.1;
    
    return Math.max(baseCost + distanceCost, 50); // Minimum $50
  };

  const handleCalculate = () => {
    if (!isFormValid()) {
      alert('Please fill in all required fields');
      return;
    }
    
    calculateMutation.mutate(calculation);
  };

  const handleSave = () => {
    if (!results) {
      alert('No calculation to save');
      return;
    }
    
    if (!isSignedIn) {
      alert('Please sign in to save calculations');
      return;
    }
    
    saveMutation.mutate({ ...calculation, results });
  };

  const handleReset = () => {
    if (window.confirm('Are you sure you want to reset all fields?')) {
      resetCalculation();
      setActiveStep(1);
    }
  };

  const isFormValid = () => {
    const { product, origin, destination } = calculation;
    return (
      product.name?.trim() &&
      product.value > 0 &&
      product.weight > 0 &&
      origin.country &&
      origin.port?.trim() &&
      destination.country &&
      destination.port?.trim()
    );
  };

  const getValidationErrors = () => {
    const errors = [];
    const { product, origin, destination } = calculation;
    
    if (!product.name?.trim()) errors.push('Product name is required');
    if (!product.value || product.value <= 0) errors.push('Product value must be greater than 0');
    if (!product.weight || product.weight <= 0) errors.push('Product weight must be greater than 0');
    if (!origin.country) errors.push('Origin country is required');
    if (!origin.port?.trim()) errors.push('Origin port/city is required');
    if (!destination.country) errors.push('Destination country is required');
    if (!destination.port?.trim()) errors.push('Destination port/city is required');
    
    return errors;
  };

  const steps = [
    { id: 1, title: 'Product Info', icon: '📦' },
    { id: 2, title: 'Shipping', icon: '🚢' },
    { id: 3, title: 'Results', icon: '📊' }
  ];

  return (
    <div className="space-y-8">
      {/* Header */}
      <div className="text-center space-y-4">
        <h1 className="text-3xl lg:text-4xl font-bold text-gray-900">Tariff Calculator</h1>
        <p className="text-lg text-gray-600 max-w-2xl mx-auto">
          Calculate import duties, taxes, and shipping costs for international trade operations.
          Get accurate estimates in real-time.
        </p>
      </div>

      {/* Progress Steps */}
      <div className="flex justify-center">
        <div className="flex items-center space-x-4 lg:space-x-8">
          {steps.map((step, index) => (
            <React.Fragment key={step.id}>
              <div
                className={`flex items-center space-x-3 cursor-pointer transition-colors ${
                  activeStep === step.id
                    ? 'text-primary-600'
                    : activeStep > step.id
                    ? 'text-green-600'
                    : 'text-gray-400'
                }`}
                onClick={() => setActiveStep(step.id)}
              >
                <div
                    className={`w-10 h-10 rounded-full flex items-center justify-center text-lg font-medium transition-colors ${
                        activeStep === step.id
                        ? 'bg-primary-500 text-white'
                        : activeStep > step.id
                        ? 'bg-green-600 text-white'
                        : 'bg-gray-200 text-gray-500'
                    }`}
                >
                  {activeStep > step.id ? '✓' : step.icon}
                </div>
                <span className="hidden sm:block font-medium">{step.title}</span>
              </div>
              {index < steps.length - 1 && (
                <div
                    className={`h-1 w-8 lg:w-16 rounded transition-colors ${
                        activeStep > step.id ? 'bg-green-600' : 'bg-gray-200'
                    }`}
                />
              )}
            </React.Fragment>
          ))}
        </div>
      </div>

      <div className="grid grid-cols-1 xl:grid-cols-12 gap-8">
        {/* Forms Section */}
        <div className="xl:col-span-7 space-y-6">
          {/* Step 1: Product Form */}
          {activeStep === 1 && (
            <div className="space-y-6">
              <ProductForm />
              <div className="flex justify-end">
                <button
                  onClick={() => setActiveStep(2)}
                  disabled={!calculation.product.name || !calculation.product.value || !calculation.product.weight}
                  className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  Next: Shipping →
                </button>
              </div>
            </div>
          )}

          {/* Step 2: Shipping Form */}
          {activeStep === 2 && (
            <div className="space-y-6">
              <ShippingForm />
              <div className="flex justify-between">
                <button
                  onClick={() => setActiveStep(1)}
                  className="btn-secondary"
                >
                  ← Back: Product
                </button>
                <button
                  onClick={() => setActiveStep(3)}
                  disabled={!calculation.origin.country || !calculation.destination.country}
                  className="btn-primary disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  Next: Calculate →
                </button>
              </div>
            </div>
          )}

          {/* Step 3: Calculation Controls */}
          {activeStep === 3 && (
            <div className="space-y-6">
              {/* Form Summary */}
              <div className="card bg-gray-50">
                <h3 className="text-lg font-semibold mb-4 text-gray-900">Calculation Summary</h3>
                <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 text-sm">
                  <div>
                    <span className="font-medium">Product:</span> {calculation.product.name}
                  </div>
                  <div>
                    <span className="font-medium">Value:</span> ${calculation.product.value?.toFixed(2)}
                  </div>
                  <div>
                    <span className="font-medium">Route:</span> {calculation.origin.country} → {calculation.destination.country}
                  </div>
                  <div>
                    <span className="font-medium">Method:</span> {calculation.shipping.method}
                  </div>
                </div>
              </div>

              {/* Validation Errors */}
              {!isFormValid() && (
                <div className="card border-red-200 bg-red-50">
                  <h4 className="font-medium text-red-800 mb-2">Please fix the following issues:</h4>
                  <ul className="text-sm text-red-700 space-y-1">
                    {getValidationErrors().map((error, index) => (
                      <li key={index}>• {error}</li>
                    ))}
                  </ul>
                </div>
              )}

              {/* Action Buttons */}
              <div className="flex flex-col sm:flex-row gap-3">
                <button
                  onClick={() => setActiveStep(2)}
                  className="btn-secondary"
                >
                  ← Back: Shipping
                </button>
                
                <button
                  onClick={handleCalculate}
                  disabled={!isFormValid() || loading}
                  className="btn-primary flex-1 disabled:opacity-50 disabled:cursor-not-allowed"
                >
                  {loading ? (
                    <div className="flex items-center justify-center space-x-2">
                      <div className="animate-spin h-5 w-5 border-2 border-white border-t-transparent rounded-full"></div>
                      <span>Calculating...</span>
                    </div>
                  ) : (
                    '🧮 Calculate Tariff'
                  )}
                </button>
                
                {results && (
                  <button
                    onClick={handleSave}
                    disabled={saveMutation.isLoading}
                    className="btn-secondary"
                    title={!isSignedIn ? 'Sign in to save calculations' : ''}
                  >
                    {saveMutation.isLoading ? 'Saving...' : '💾 Save'}
                  </button>
                )}
                
                <button
                  onClick={handleReset}
                  className="btn-secondary"
                >
                  🔄 Reset
                </button>
              </div>
            </div>
          )}
        </div>

        {/* Results Section */}
        <div className="xl:col-span-5">
          <div className="sticky top-6">
            <ResultsDisplay 
              results={results} 
              loading={loading} 
              error={error} 
            />
          </div>
        </div>
      </div>
    </div>
  );
};

export default Calculator;
