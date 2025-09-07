import React from 'react';
import { Link } from '@tanstack/react-router';
import { useAuth } from '@clerk/clerk-react';

const Home = () => {
  const { isSignedIn } = useAuth();

  const features = [
    {
      icon: (
        <svg className="w-8 h-8 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 7h6m0 10v-3m-3 3h.01M9 17h.01M9 14h.01M12 14h.01M15 11h.01M12 11h.01M9 11h.01M7 21h10a2 2 0 002-2V5a2 2 0 00-2-2H7a2 2 0 002 2z" />
        </svg>
      ),
      title: 'Accurate Calculations',
      description: 'Get precise tariff calculations using real-time data from official trade APIs and current exchange rates.'
    },
    {
      icon: (
        <svg className="w-8 h-8 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 10V3L4 14h7v7l9-11h-7z" />
        </svg>
      ),
      title: 'Lightning Fast',
      description: 'Calculate complex tariffs and shipping costs in seconds. No more waiting hours for estimates.'
    },
    {
      icon: (
        <svg className="w-8 h-8 text-primary-600" fill="none" stroke="currentColor" viewBox="0 0 24 24">
          <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
        </svg>
      ),
      title: 'Always Secure',
      description: 'Your sensitive trade data is protected with enterprise-grade security and end-to-end encryption.'
    }
  ];

  const benefits = [
    'Real-time HS code lookup and verification',
    'Dynamic shipping cost estimation',
    'Multi-currency support with live exchange rates',
    'Save and manage calculation history',
    'Export results in multiple formats',
    'Mobile-friendly responsive design'
  ];

  return (
    <div className="space-y-16">
      {/* Hero Section */}
      <div className="text-center space-y-8">
        <div className="space-y-4">
            <h1 className="text-4xl sm:text-5xl lg:text-6xl font-bold text-gray-900">
                <span className="text-primary-500">TariffEase</span>
            </h1>
            <p className="text-xl lg:text-2xl text-gray-600 max-w-3xl mx-auto leading-relaxed">
                Calculate import duties, taxes, and shipping costs with precision. 
                Make informed decisions for your international trade operations.
            </p>
            </div>

        <div className="flex flex-col sm:flex-row gap-4 justify-center">
            {isSignedIn ? (
                <Link to="/calculator" className="btn-primary text-lg px-8 py-4">
                Start Calculating →
                </Link>
            ) : (
                <>
                <Link to="/sign-up" className="btn-primary text-lg px-8 py-4">
                    Get Started Free
                </Link>
                <Link to="/sign-in" className="btn-secondary text-lg px-8 py-4">
                    Sign In
                </Link>
                </>
            )}
        </div>

        {/* Trust Indicators */}
        <div className="flex flex-wrap justify-center items-center gap-8 text-sm text-gray-500">
          <div className="flex items-center space-x-2">
            <svg className="w-5 h-5 text-green-500" fill="currentColor" viewBox="0 0 20 20">
              <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
            </svg>
            <span>Free to use</span>
          </div>
          <div className="flex items-center space-x-2">
            <svg className="w-5 h-5 text-green-500" fill="currentColor" viewBox="0 0 20 20">
              <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
            </svg>
            <span>No credit card required</span>
          </div>
          <div className="flex items-center space-x-2">
            <svg className="w-5 h-5 text-green-500" fill="currentColor" viewBox="0 0 20 20">
              <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
            </svg>
            <span>Instant results</span>
          </div>
        </div>
      </div>

      {/* Features Section */}
      <div className="grid grid-cols-1 md:grid-cols-3 gap-8">
        {features.map((feature, index) => (
          <div key={index} className="text-center space-y-4">
            <div className="w-16 h-16 bg-primary-100 rounded-2xl flex items-center justify-center mx-auto">
              {feature.icon}
            </div>
            <h3 className="text-xl font-semibold text-gray-900">{feature.title}</h3>
            <p className="text-gray-600 leading-relaxed">{feature.description}</p>
          </div>
        ))}
      </div>

      {/* Benefits Section */}
      <div className="bg-white rounded-2xl border border-gray-200 p-8 lg:p-12">
        <div className="grid grid-cols-1 lg:grid-cols-2 gap-8 items-center">
          <div className="space-y-6">
            <h2 className="text-3xl font-bold text-gray-900">
              Everything you need for tariff calculations
            </h2>
            <p className="text-lg text-gray-600">
              Our comprehensive platform provides all the tools and data you need 
              to make accurate trade cost calculations.
            </p>
            <ul className="space-y-3">
              {benefits.map((benefit, index) => (
                <li key={index} className="flex items-start space-x-3">
                  <svg className="w-5 h-5 text-primary-600 mt-0.5 flex-shrink-0" fill="currentColor" viewBox="0 0 20 20">
                    <path fillRule="evenodd" d="M16.707 5.293a1 1 0 010 1.414l-8 8a1 1 0 01-1.414 0l-4-4a1 1 0 011.414-1.414L8 12.586l7.293-7.293a1 1 0 011.414 0z" clipRule="evenodd" />
                  </svg>
                  <span className="text-gray-700">{benefit}</span>
                </li>
              ))}
            </ul>
          </div>
          
          <div className="bg-gradient-to-br from-primary-50 to-blue-50 rounded-xl p-8 text-center">
            <div className="text-6xl mb-4">📊</div>
            <h3 className="text-xl font-semibold text-gray-900 mb-2">
              Ready to get started?
            </h3>
            <p className="text-gray-600 mb-6">
              Join thousands of traders who trust TariffEase for their calculations.
            </p>
            {!isSignedIn && (
              <Link to="/sign-up" className="btn-primary">
                Create Free Account
              </Link>
            )}
          </div>
        </div>
      </div>

      {/* CTA Section */}
      <div className="text-center gradient-primary rounded-2xl p-8 lg:p-12 text-white">
        <h2 className="text-3xl font-bold mb-4">
            Start calculating tariffs today
        </h2>
        <p className="text-xl text-primary-100 mb-8 max-w-2xl mx-auto">
            Get accurate, real-time calculations for your international trade operations. 
            No setup fees, no hidden costs.
        </p>
        <Link 
            to="/calculator" 
            className="inline-flex items-center space-x-2 bg-white text-primary-500 font-medium py-3 px-8 rounded-lg hover:bg-gray-50 transition-colors"
        >
            <span>Open Calculator</span>
            <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M13 7l5 5m0 0l-5 5m5-5H6" />
            </svg>
        </Link>
        </div>
    </div>
  );
};

export default Home;
