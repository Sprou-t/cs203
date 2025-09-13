'use client'

import Link from 'next/link'
import { Calculator, Zap, Shield, Check, ArrowRight, BarChart3 } from 'lucide-react'
import { useTheme } from 'next-themes'
import { useUser } from '@clerk/nextjs'
import { useEffect, useState } from 'react'

export default function HomePage() {
  const { resolvedTheme } = useTheme()
  const { isSignedIn, isLoaded } = useUser()
  const [mounted, setMounted] = useState(false)

  useEffect(() => {
    setMounted(true)
  }, [])

  const isDark = mounted ? resolvedTheme === 'dark' : true

  const features = [
    {
      icon: Calculator,
      title: 'Accurate Calculations',
      description: 'Get precise tariff calculations using real-time data from official trade APIs and current exchange rates.'
    },
    {
      icon: Zap,
      title: 'Lightning Fast',
      description: 'Calculate complex tariffs and shipping costs in seconds. No more waiting hours for estimates.'
    },
    {
      icon: Shield,
      title: 'Always Secure',
      description: 'Your sensitive trade data is protected with enterprise-grade security and end-to-end encryption.'
    }
  ]

  const benefits = [
    'Real-time HS code lookup and verification',
    'Dynamic shipping cost estimation',
    'Multi-currency support with live exchange rates',
    'Save and manage calculation history',
    'Export results in multiple formats',
    'Mobile-friendly responsive design'
  ]

  return (
    <div 
      className="min-h-screen transition-all"
      style={{
        backgroundColor: isDark ? '#111827' : '#ffffff',
        color: isDark ? '#ffffff' : '#1f2937',
        transition: 'all 0.3s ease'
      }}
    >
      <div 
        className="container mx-auto px-4 py-20"
        style={{ maxWidth: '1200px', margin: '0 auto', padding: '5rem 1rem', display: 'flex', flexDirection: 'column', gap: '4rem' }}
      >
        
        {/* Hero Section */}
        <div className="text-center" style={{ textAlign: 'center', display: 'flex', flexDirection: 'column', gap: '2rem' }}>
          <div style={{ display: 'flex', flexDirection: 'column', gap: '1rem' }}>
            <h1 
              className="font-bold"
              style={{ 
                fontSize: 'clamp(2.5rem, 8vw, 4rem)', 
                fontWeight: 'bold',
                color: isDark ? '#f9fafb' : '#111827',
                lineHeight: '1.1'
              }}
            >
              <span style={{ color: '#06b6d4' }}>TariffEase</span>
            </h1>
            <p 
              className="leading-relaxed"
              style={{ 
                fontSize: 'clamp(1.125rem, 4vw, 1.5rem)', 
                maxWidth: '48rem', 
                margin: '0 auto',
                color: isDark ? '#d1d5db' : '#6b7280',
                lineHeight: '1.75'
              }}
            >
              Calculate import duties, taxes, and shipping costs with precision. 
              Make informed decisions for your international trade operations.
            </p>
          </div>
          
          {/* Show different buttons based on auth state */}
          {mounted && isLoaded && (
            <div 
              className="flex flex-col sm:flex-row gap-4 justify-center"
              style={{ display: 'flex', flexDirection: 'column', gap: '1rem', justifyContent: 'center' }}
            >
              {isSignedIn ? (
                <Link 
                  href="/calculator"
                  className="inline-flex items-center gap-2 justify-center font-semibold transition-colors"
                  style={{
                    backgroundColor: '#06b6d4',
                    color: '#ffffff',
                    padding: '1rem 2rem',
                    borderRadius: '0.5rem',
                    fontWeight: '600',
                    textDecoration: 'none',
                    display: 'inline-flex',
                    alignItems: 'center',
                    gap: '0.5rem',
                    justifyContent: 'center',
                    fontSize: '1.125rem',
                    transition: 'all 0.3s ease'
                  }}
                  onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#0891b2'}
                  onMouseLeave={(e) => e.currentTarget.style.backgroundColor = '#06b6d4'}
                >
                  Start Calculating
                  <ArrowRight style={{ width: '1.25rem', height: '1.25rem' }} />
                </Link>
              ) : (
                <>
                  <Link 
                    href="/sign-up"
                    className="inline-flex items-center gap-2 justify-center font-semibold transition-colors"
                    style={{
                      backgroundColor: '#06b6d4',
                      color: '#ffffff',
                      padding: '1rem 2rem',
                      borderRadius: '0.5rem',
                      fontWeight: '600',
                      textDecoration: 'none',
                      display: 'inline-flex',
                      alignItems: 'center',
                      gap: '0.5rem',
                      justifyContent: 'center',
                      fontSize: '1.125rem',
                      transition: 'all 0.3s ease'
                    }}
                    onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#0891b2'}
                    onMouseLeave={(e) => e.currentTarget.style.backgroundColor = '#06b6d4'}
                  >
                    Get Started Free
                  </Link>
                  <Link 
                    href="/sign-in"
                    className="font-semibold transition-colors"
                    style={{
                      border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
                      color: isDark ? '#d1d5db' : '#6b7280',
                      backgroundColor: 'transparent',
                      padding: '1rem 2rem',
                      borderRadius: '0.5rem',
                      fontWeight: '600',
                      textDecoration: 'none',
                      fontSize: '1.125rem',
                      transition: 'all 0.3s ease'
                    }}
                    onMouseEnter={(e) => {
                      e.currentTarget.style.borderColor = '#06b6d4'
                      e.currentTarget.style.color = '#06b6d4'
                    }}
                    onMouseLeave={(e) => {
                      e.currentTarget.style.borderColor = isDark ? '#374151' : '#d1d5db'
                      e.currentTarget.style.color = isDark ? '#d1d5db' : '#6b7280'
                    }}
                  >
                    Sign In
                  </Link>
                </>
              )}
            </div>
          )}

          {/* Trust Indicators */}
          <div 
            className="flex flex-wrap justify-center items-center gap-8 text-sm"
            style={{ 
              display: 'flex', 
              flexWrap: 'wrap', 
              justifyContent: 'center', 
              alignItems: 'center', 
              gap: '2rem', 
              fontSize: '0.875rem',
              color: isDark ? '#9ca3af' : '#6b7280'
            }}
          >
            {[
              { text: 'Free to use' },
              { text: 'No credit card required' },
              { text: 'Instant results' }
            ].map((item, index) => (
              <div key={index} className="flex items-center gap-2" style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
                <Check style={{ width: '1.25rem', height: '1.25rem', color: '#10b981' }} />
                <span>{item.text}</span>
              </div>
            ))}
          </div>
        </div>

        {/* Features Section */}
        <div 
          className="grid grid-cols-1 md:grid-cols-3 gap-8"
          style={{ 
            display: 'grid', 
            gridTemplateColumns: 'repeat(auto-fit, minmax(320px, 1fr))', 
            gap: '2rem'
          }}
        >
          {features.map((feature, index) => {
            const IconComponent = feature.icon
            return (
              <div 
                key={index} 
                className="text-center transition-all"
                style={{ textAlign: 'center', display: 'flex', flexDirection: 'column', gap: '1rem' }}
              >
                <div 
                  className="w-16 h-16 rounded-2xl flex items-center justify-center mx-auto"
                  style={{ 
                    width: '4rem', 
                    height: '4rem', 
                    backgroundColor: isDark ? 'rgba(6, 182, 212, 0.1)' : 'rgba(6, 182, 212, 0.05)',
                    borderRadius: '1rem', 
                    display: 'flex', 
                    alignItems: 'center', 
                    justifyContent: 'center', 
                    margin: '0 auto'
                  }}
                >
                  <IconComponent style={{ width: '2rem', height: '2rem', color: '#06b6d4' }} />
                </div>
                <h3 
                  className="text-xl font-semibold"
                  style={{ 
                    fontSize: '1.25rem', 
                    fontWeight: '600',
                    color: isDark ? '#ffffff' : '#1f2937'
                  }}
                >
                  {feature.title}
                </h3>
                <p 
                  className="leading-relaxed"
                  style={{ 
                    lineHeight: '1.75',
                    color: isDark ? '#d1d5db' : '#6b7280'
                  }}
                >
                  {feature.description}
                </p>
              </div>
            )
          })}
        </div>

        {/* Benefits Section */}
        <div 
          className="rounded-2xl border p-8 lg:p-12"
          style={{
            backgroundColor: isDark ? '#1f2937' : '#ffffff',
            borderRadius: '1rem',
            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            padding: '3rem'
          }}
        >
          <div 
            className="grid grid-cols-1 lg:grid-cols-2 gap-8 items-center"
            style={{ 
              display: 'grid', 
              gridTemplateColumns: 'repeat(auto-fit, minmax(400px, 1fr))', 
              gap: '2rem', 
              alignItems: 'center'
            }}
          >
            <div style={{ display: 'flex', flexDirection: 'column', gap: '1.5rem' }}>
              <h2 
                className="text-3xl font-bold"
                style={{ 
                  fontSize: '1.875rem', 
                  fontWeight: 'bold',
                  color: isDark ? '#ffffff' : '#1f2937'
                }}
              >
                Everything you need for tariff calculations
              </h2>
              <p 
                className="text-lg"
                style={{ 
                  fontSize: '1.125rem',
                  color: isDark ? '#d1d5db' : '#6b7280'
                }}
              >
                Our comprehensive platform provides all the tools and data you need 
                to make accurate trade cost calculations.
              </p>
              <ul style={{ listStyle: 'none', padding: 0, margin: 0, display: 'flex', flexDirection: 'column', gap: '0.75rem' }}>
                {benefits.map((benefit, index) => (
                  <li key={index} style={{ display: 'flex', alignItems: 'flex-start', gap: '0.75rem' }}>
                    <Check style={{ width: '1.25rem', height: '1.25rem', color: '#06b6d4', marginTop: '2px', flexShrink: 0 }} />
                    <span style={{ color: isDark ? '#e5e7eb' : '#374151' }}>{benefit}</span>
                  </li>
                ))}
              </ul>
            </div>
            
            {/* Ready to Get Started Box */}
            <div 
              className="rounded-xl p-8 text-center"
              style={{
                background: isDark 
                  ? 'linear-gradient(135deg, rgba(6, 182, 212, 0.1), rgba(59, 130, 246, 0.1))' 
                  : 'linear-gradient(135deg, rgba(6, 182, 212, 0.05), rgba(59, 130, 246, 0.05))',
                borderRadius: '0.75rem',
                padding: '2rem',
                textAlign: 'center'
              }}
            >
              <div 
                className="mb-4"
                style={{ 
                  width: '4rem', 
                  height: '4rem', 
                  backgroundColor: '#06b6d4',
                  borderRadius: '1rem', 
                  display: 'flex', 
                  alignItems: 'center', 
                  justifyContent: 'center', 
                  margin: '0 auto 1.5rem auto'
                }}
              >
                <BarChart3 style={{ width: '2rem', height: '2rem', color: '#ffffff' }} />
              </div>
              
              <h3 
                className="text-xl font-semibold mb-2"
                style={{ 
                  fontSize: '1.25rem', 
                  fontWeight: '600',
                  color: isDark ? '#ffffff' : '#1f2937',
                  marginBottom: '0.5rem'
                }}
              >
                Ready to get started?
              </h3>
              <p 
                className="mb-6"
                style={{ 
                  color: isDark ? '#d1d5db' : '#6b7280',
                  marginBottom: '1.5rem'
                }}
              >
                Join thousands of traders who trust TariffEase for their calculations.
              </p>
              {mounted && isLoaded && !isSignedIn && (
                <Link 
                  href="/sign-up"
                  className="font-medium transition-colors"
                  style={{
                    backgroundColor: '#06b6d4',
                    color: '#ffffff',
                    padding: '0.75rem 1.5rem',
                    borderRadius: '0.5rem',
                    fontWeight: '500',
                    textDecoration: 'none',
                    transition: 'all 0.3s ease',
                    display: 'inline-block'
                  }}
                  onMouseEnter={(e) => e.currentTarget.style.backgroundColor = '#0891b2'}
                  onMouseLeave={(e) => e.currentTarget.style.backgroundColor = '#06b6d4'}
                >
                  Create Free Account
                </Link>
              )}
            </div>
          </div>
        </div>

        {/* CTA Section */}
        <div 
          className="text-center rounded-2xl p-8 lg:p-12 text-white"
          style={{
            background: 'linear-gradient(135deg, #06b6d4, #0891b2)',
            borderRadius: '1rem',
            padding: '3rem',
            textAlign: 'center',
            color: '#ffffff'
          }}
        >
          <h2 
            className="text-3xl font-bold mb-4"
            style={{ fontSize: '1.875rem', fontWeight: 'bold', marginBottom: '1rem' }}
          >
            Start calculating tariffs today
          </h2>
          <p 
            className="text-xl mb-8 max-w-2xl mx-auto"
            style={{ 
              fontSize: '1.25rem', 
              color: 'rgba(255, 255, 255, 0.9)',
              marginBottom: '2rem', 
              maxWidth: '42rem', 
              margin: '0 auto 2rem auto'
            }}
          >
            Get accurate, real-time calculations for your international trade operations. 
            No setup fees, no hidden costs.
          </p>
          <Link 
            href="/calculator"
            className="inline-flex items-center space-x-2 font-medium transition-colors"
            style={{
              backgroundColor: '#ffffff',
              color: '#06b6d4',
              padding: '0.75rem 2rem',
              borderRadius: '0.5rem',
              fontWeight: '500',
              textDecoration: 'none',
              display: 'inline-flex',
              alignItems: 'center',
              gap: '0.5rem',
              transition: 'all 0.3s ease'
            }}
            onMouseEnter={(e) => {
              e.currentTarget.style.backgroundColor = 'rgba(255, 255, 255, 0.9)'
              e.currentTarget.style.transform = 'translateY(-2px)'
            }}
            onMouseLeave={(e) => {
              e.currentTarget.style.backgroundColor = '#ffffff'
              e.currentTarget.style.transform = 'translateY(0)'
            }}
          >
            <span>Open Calculator</span>
            <ArrowRight style={{ width: '1.25rem', height: '1.25rem' }} />
          </Link>
        </div>
      </div>
    </div>
  )
}
