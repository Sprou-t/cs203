import React from 'react';

const ResultsDisplay = ({ results, loading, error }) => {
  if (loading) {
    return (
      <div className="space-y-6">
        <div className="card animate-pulse">
          <div className="h-6 bg-gray-200 rounded w-1/3 mb-6"></div>
          <div className="grid grid-cols-3 gap-4">
            {[1, 2, 3].map((i) => (
              <div key={i} className="text-center p-4 bg-gray-50 rounded-lg">
                <div className="h-8 bg-gray-200 rounded mb-2"></div>
                <div className="h-4 bg-gray-200 rounded w-20 mx-auto"></div>
              </div>
            ))}
          </div>
        </div>
        
        <div className="card animate-pulse">
          <div className="h-6 bg-gray-200 rounded w-1/4 mb-4"></div>
          <div className="space-y-3">
            {[1, 2, 3, 4, 5].map((i) => (
              <div key={i} className="flex justify-between">
                <div className="h-4 bg-gray-200 rounded w-1/3"></div>
                <div className="h-4 bg-gray-200 rounded w-1/4"></div>
              </div>
            ))}
          </div>
        </div>
      </div>
    );
  }

  if (error) {
    return (
      <div className="card border-red-200 bg-red-50">
        <div className="flex items-start space-x-3">
          <div className="flex-shrink-0">
            <svg className="h-6 w-6 text-red-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
              <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
            </svg>
          </div>
          <div className="flex-1">
            <h3 className="text-sm font-medium text-red-800 mb-1">
              Calculation Error
            </h3>
            <div className="text-sm text-red-700">
              {error.message || 'Failed to calculate tariff. Please check your inputs and try again.'}
            </div>
            <button 
              onClick={() => window.location.reload()} 
              className="mt-3 text-sm text-red-800 underline hover:text-red-900"
            >
              Try Again
            </button>
          </div>
        </div>
      </div>
    );
  }

  if (!results) {
    return (
      <div className="card text-center py-12">
        <div className="text-gray-400 mb-4">
          <svg className="mx-auto h-16 w-16" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={1} d="M9 7h6m0 10v-3m-3 3h.01M9 17h.01M9 14h.01M12 14h.01M15 11h.01M12 11h.01M9 11h.01M7 21h10a2 2 0 002-2V5a2 2 0 00-2-2H7a2 2 0 002 2z" />
          </svg>
        </div>
        <h3 className="text-lg font-medium text-gray-900 mb-2">Ready to Calculate</h3>
        <p className="text-gray-500">Fill out the product and shipping information to get your tariff calculation</p>
      </div>
    );
  }

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD'
    }).format(amount || 0);
  };

  return (
    <div className="space-y-6">
      {/* Summary Cards */}
      <div className="card">
        <h3 className="text-xl font-semibold mb-6 text-gray-900">Calculation Summary</h3>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-4">
          <div className="text-center p-6 bg-gradient-to-br from-blue-50 to-blue-100 rounded-xl">
            <div className="text-3xl font-bold text-blue-600 mb-2">
              {formatCurrency(results.totalCost)}
            </div>
            <div className="text-sm font-medium text-blue-800">Total Cost</div>
          </div>
          
          <div className="text-center p-6 bg-gradient-to-br from-green-50 to-green-100 rounded-xl">
            <div className="text-3xl font-bold text-green-600 mb-2">
              {results.tariffRate || '0'}%
            </div>
            <div className="text-sm font-medium text-green-800">Tariff Rate</div>
          </div>
          
          <div className="text-center p-6 bg-gradient-to-br from-purple-50 to-purple-100 rounded-xl">
            <div className="text-3xl font-bold text-purple-600 mb-2">
              {formatCurrency(results.dutyAmount)}
            </div>
            <div className="text-sm font-medium text-purple-800">Customs Duty</div>
          </div>
        </div>
      </div>

      {/* Detailed Breakdown */}
      <div className="card">
        <h3 className="text-xl font-semibold mb-6 text-gray-900">Cost Breakdown</h3>
        <div className="space-y-4">
          <div className="overflow-x-auto">
            <table className="min-w-full">
              <tbody className="divide-y divide-gray-200">
                <tr className="hover:bg-gray-50">
                  <td className="py-4 text-sm font-medium text-gray-900">Product Value</td>
                  <td className="py-4 text-sm text-gray-500 text-right">
                    {formatCurrency(results.productValue)}
                  </td>
                </tr>
                <tr className="hover:bg-gray-50">
                  <td className="py-4 text-sm font-medium text-gray-900">Shipping Cost</td>
                  <td className="py-4 text-sm text-gray-500 text-right">
                    {formatCurrency(results.shippingCost)}
                  </td>
                </tr>
                {results.insurance && (
                  <tr className="hover:bg-gray-50">
                    <td className="py-4 text-sm font-medium text-gray-900">Insurance</td>
                    <td className="py-4 text-sm text-gray-500 text-right">
                      {formatCurrency(results.insurance)}
                    </td>
                  </tr>
                )}
                <tr className="hover:bg-gray-50">
                  <td className="py-4 text-sm font-medium text-gray-900">Customs Duty ({results.tariffRate}%)</td>
                  <td className="py-4 text-sm text-gray-500 text-right">
                    {formatCurrency(results.dutyAmount)}
                  </td>
                </tr>
                {results.additionalFees && results.additionalFees > 0 && (
                  <tr className="hover:bg-gray-50">
                    <td className="py-4 text-sm font-medium text-gray-900">Additional Fees</td>
                    <td className="py-4 text-sm text-gray-500 text-right">
                      {formatCurrency(results.additionalFees)}
                    </td>
                  </tr>
                )}
              </tbody>
              <tfoot className="border-t-2 border-gray-300">
                <tr className="bg-gray-50">
                  <td className="py-4 text-base font-bold text-gray-900">Total Cost</td>
                  <td className="py-4 text-base font-bold text-gray-900 text-right">
                    {formatCurrency(results.totalCost)}
                  </td>
                </tr>
              </tfoot>
            </table>
          </div>
        </div>
      </div>

      {/* Additional Information */}
      {results.notes && results.notes.length > 0 && (
        <div className="card bg-yellow-50 border-yellow-200">
          <div className="flex items-start space-x-3">
            <div className="flex-shrink-0">
              <svg className="h-6 w-6 text-yellow-600" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 16h-1v-4h-1m1-4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
            <div>
              <h4 className="font-medium text-yellow-800 mb-2">Important Notes</h4>
              <ul className="text-sm text-yellow-700 space-y-1">
                {results.notes.map((note, index) => (
                  <li key={index} className="flex items-start space-x-2">
                    <span className="block w-1 h-1 bg-yellow-600 rounded-full mt-2 flex-shrink-0"></span>
                    <span>{note}</span>
                  </li>
                ))}
              </ul>
            </div>
          </div>
        </div>
      )}

      {/* Action Buttons */}
      <div className="flex flex-wrap gap-3">
        <button 
          onClick={() => window.print()} 
          className="btn-secondary flex items-center space-x-2"
        >
          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M17 17h2a2 2 0 002-2v-4a2 2 0 00-2-2H5a2 2 0 00-2 2v4a2 2 0 002 2h2m2 4h6a2 2 0 002-2v-4a2 2 0 00-2-2H9a2 2 0 00-2 2v4a2 2 0 002 2zm8-12V5a2 2 0 00-2-2H9a2 2 0 00-2 2v4h10z" />
          </svg>
          <span>Print</span>
        </button>
        
        <button 
          onClick={() => {
            const data = JSON.stringify(results, null, 2);
            const blob = new Blob([data], { type: 'application/json' });
            const url = URL.createObjectURL(blob);
            const a = document.createElement('a');
            a.href = url;
            a.download = 'tariff-calculation.json';
            a.click();
            URL.revokeObjectURL(url);
          }}
          className="btn-secondary flex items-center space-x-2"
        >
          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M12 10v6m0 0l-3-3m3 3l3-3m2 8H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
          </svg>
          <span>Export</span>
        </button>
      </div>
    </div>
  );
};

export default ResultsDisplay;
