'use client'

import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { Calculator, Globe, DollarSign, Package, Search, Plus, ArrowRight } from 'lucide-react'

export default function CalculatorPage() {
  const { isSignedIn, isLoaded } = useUser()
  const router = useRouter()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  // Redirect to sign-in if not authenticated
  useEffect(() => {
    if (isLoaded && !isSignedIn) {
      router.push('/sign-in')
    }
  }, [isLoaded, isSignedIn, router])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  // Show loading while checking auth
  if (!isLoaded) {
    return (
      <div 
        className="min-h-screen flex items-center justify-center"
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: isDark ? '#111827' : '#ffffff'
        }}
      >
        <div style={{ color: isDark ? '#ffffff' : '#1f2937' }}>Loading...</div>
      </div>
    )
  }

  // Show loading while redirecting if not signed in
  if (!isSignedIn) {
    return (
      <div 
        className="min-h-screen flex items-center justify-center"
        style={{
          minHeight: '100vh',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          backgroundColor: isDark ? '#111827' : '#ffffff'
        }}
      >
        <div style={{ color: isDark ? '#ffffff' : '#1f2937' }}>Redirecting to sign in...</div>
      </div>
    )
  }

  const calculationSteps = [
    {
      icon: Package,
      title: 'Product Information',
      description: 'Enter product details, weight, and dimensions'
    },
    {
      icon: Search,
      title: 'HS Code Lookup',
      description: 'Find the correct Harmonized System code'
    },
    {
      icon: Globe,
      title: 'Origin & Destination',
      description: 'Select countries for import/export'
    },
    {
      icon: DollarSign,
      title: 'Calculate Duties',
      description: 'Get precise tariff and tax calculations'
    }
  ]

  const recentCalculations = [
    { product: 'Electronic Components', origin: 'China', destination: 'USA', amount: '$2,450', date: '2 hours ago' },
    { product: 'Textile Materials', origin: 'India', destination: 'UK', amount: '$1,230', date: '1 day ago' },
    { product: 'Steel Products', origin: 'Germany', destination: 'Canada', amount: '$5,670', date: '3 days ago' }
  ]

  return (
    <div 
      className="min-h-screen"
      style={{
        minHeight: '100vh',
        backgroundColor: isDark ? '#111827' : '#ffffff',
        transition: 'all 0.3s ease'
      }}
    >
      <div className="container mx-auto px-4 py-8" style={{ maxWidth: '1200px', margin: '0 auto', padding: '2rem 1rem' }}>
        {/* Header */}
        <div className="mb-8" style={{ marginBottom: '2rem' }}>
          <h1 
            className="text-4xl font-bold mb-2"
            style={{ fontSize: '2.25rem', fontWeight: 'bold', color: '#06b6d4', marginBottom: '0.5rem' }}
          >
            Tariff Calculator
          </h1>
          <p style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>
            Calculate import duties, taxes, and shipping costs with precision
          </p>
        </div>

        {/* Quick Start Card */}
        <div 
          className="p-6 rounded-lg border mb-8"
          style={{
            backgroundColor: isDark ? '#1f2937' : '#f9fafb',
            padding: '1.5rem',
            borderRadius: '0.5rem',
            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            marginBottom: '2rem'
          }}
        >
          <div className="flex items-center justify-between mb-4" style={{ display: 'flex', alignItems: 'center', justifyContent: 'space-between', marginBottom: '1rem' }}>
            <h2 
              className="text-xl font-semibold"
              style={{ fontSize: '1.25rem', fontWeight: '600', color: isDark ? '#ffffff' : '#1f2937' }}
            >
              Start New Calculation
            </h2>
            <button 
              className="inline-flex items-center gap-2 font-medium transition-colors"
              style={{
                backgroundColor: '#06b6d4',
                color: '#ffffff',
                padding: '0.75rem 1.5rem',
                borderRadius: '0.5rem',
                fontWeight: '500',
                border: 'none',
                cursor: 'pointer',
                display: 'inline-flex',
                alignItems: 'center',
                gap: '0.5rem',
                transition: 'all 0.3s ease'
              }}
              onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#0891b2'}
              onMouseLeave={(e) => e.currentTarget.style.backgroundColor = '#06b6d4'}
              onClick={() => alert('Calculator feature coming soon!')}
            >
              <Plus style={{ width: '1rem', height: '1rem' }} />
              New Calculation
            </button>
          </div>
          <p style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>
            Ready to calculate? Click "New Calculation" to start determining duties and taxes for your shipment.
          </p>
        </div>

        {/* Calculation Steps */}
        <div className="mb-8" style={{ marginBottom: '2rem' }}>
          <h2 
            className="text-2xl font-semibold mb-6"
            style={{ fontSize: '1.5rem', fontWeight: '600', color: isDark ? '#ffffff' : '#1f2937', marginBottom: '1.5rem' }}
          >
            How It Works
          </h2>
          <div 
            className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6"
            style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))', gap: '1.5rem' }}
          >
            {calculationSteps.map((step, index) => {
              const IconComponent = step.icon
              return (
                <div 
                  key={index}
                  className="p-6 rounded-lg border text-center"
                  style={{
                    backgroundColor: isDark ? '#1f2937' : '#ffffff',
                    padding: '1.5rem',
                    borderRadius: '0.5rem',
                    border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                    textAlign: 'center',
                    transition: 'all 0.3s ease'
                  }}
                >
                  <div 
                    className="w-12 h-12 rounded-lg flex items-center justify-center mx-auto mb-4"
                    style={{
                      width: '3rem',
                      height: '3rem',
                      backgroundColor: index === 0 ? '#06b6d4' : (isDark ? '#374151' : '#e5e7eb'),
                      borderRadius: '0.5rem',
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      margin: '0 auto 1rem auto'
                    }}
                  >
                    <IconComponent 
                      style={{ 
                        width: '1.5rem', 
                        height: '1.5rem', 
                        color: index === 0 ? '#ffffff' : (isDark ? '#9ca3af' : '#6b7280')
                      }} 
                    />
                  </div>
                  <h3 
                    className="font-semibold mb-2"
                    style={{ 
                      fontWeight: '600', 
                      marginBottom: '0.5rem',
                      color: isDark ? '#ffffff' : '#1f2937'
                    }}
                  >
                    {step.title}
                  </h3>
                  <p 
                    className="text-sm"
                    style={{ 
                      fontSize: '0.875rem',
                      color: isDark ? '#9ca3af' : '#6b7280'
                    }}
                  >
                    {step.description}
                  </p>
                </div>
              )
            })}
          </div>
        </div>

        {/* Recent Calculations */}
        <div>
          <h2 
            className="text-2xl font-semibold mb-6"
            style={{ fontSize: '1.5rem', fontWeight: '600', color: isDark ? '#ffffff' : '#1f2937', marginBottom: '1.5rem' }}
          >
            Recent Calculations
          </h2>
          <div 
            className="rounded-lg border"
            style={{
              backgroundColor: isDark ? '#1f2937' : '#ffffff',
              borderRadius: '0.5rem',
              border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
              overflow: 'hidden'
            }}
          >
            <div style={{ display: 'flex', flexDirection: 'column' }}>
              {recentCalculations.map((calc, index) => (
                <div 
                  key={index}
                  className="p-4 flex items-center justify-between hover:bg-opacity-50 transition-colors"
                  style={{
                    padding: '1rem',
                    display: 'flex',
                    alignItems: 'center',
                    justifyContent: 'space-between',
                    borderBottom: index < recentCalculations.length - 1 ? `1px solid ${isDark ? '#374151' : '#e5e7eb'}` : 'none',
                    cursor: 'pointer',
                    transition: 'all 0.3s ease'
                  }}
                  onMouseEnter={(e) => e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#f3f4f6'}
                  onMouseLeave={(e) => e.currentTarget.style.backgroundColor = 'transparent'}
                  onClick={() => alert('View calculation details - feature coming soon!')}
                >
                  <div style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                    <div 
                      className="w-10 h-10 rounded-lg flex items-center justify-center"
                      style={{
                        width: '2.5rem',
                        height: '2.5rem',
                        backgroundColor: isDark ? '#374151' : '#e5e7eb',
                        borderRadius: '0.5rem',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center'
                      }}
                    >
                      <Package style={{ width: '1.25rem', height: '1.25rem', color: '#06b6d4' }} />
                    </div>
                    <div>
                      <p 
                        className="font-medium"
                        style={{ fontWeight: '500', color: isDark ? '#ffffff' : '#1f2937' }}
                      >
                        {calc.product}
                      </p>
                      <p 
                        className="text-sm"
                        style={{ fontSize: '0.875rem', color: isDark ? '#9ca3af' : '#6b7280' }}
                      >
                        {calc.origin} → {calc.destination}
                      </p>
                    </div>
                  </div>
                  <div style={{ textAlign: 'right', display: 'flex', alignItems: 'center', gap: '1rem' }}>
                    <div>
                      <p 
                        className="font-semibold"
                        style={{ fontWeight: '600', color: '#10b981' }}
                      >
                        {calc.amount}
                      </p>
                      <p 
                        className="text-sm"
                        style={{ fontSize: '0.875rem', color: isDark ? '#9ca3af' : '#6b7280' }}
                      >
                        {calc.date}
                      </p>
                    </div>
                    <ArrowRight style={{ width: '1rem', height: '1rem', color: isDark ? '#6b7280' : '#9ca3af' }} />
                  </div>
                </div>
              ))}
            </div>
          </div>
        </div>
      </div>
    </div>
  )
}
