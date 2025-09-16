'use client'

import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { ProductInfoFormComponent } from '@/features/tariff-calculator/components/product-info-form'
import { ShippingInfoFormComponent } from '@/features/tariff-calculator/components/shipping-info-form'
import { ProductInfoForm, ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'
import { CheckCircle, ArrowRight, ArrowLeft } from 'lucide-react'
import { api, type CalculateTariffResponse } from '@/lib/api-client'
import { mapFormsToCalculateTariffRequest } from '@/features/tariff-calculator/utils/mappers'

export default function CalculatorPage() {
  const { isSignedIn, isLoaded } = useUser()
  const router = useRouter()
  const { resolvedTheme } = useTheme()
  const [mounted, setMounted] = useState(false)
  const [currentStep, setCurrentStep] = useState(1)
  const [productData, setProductData] = useState<ProductInfoForm | null>(null)
  const [shippingData, setShippingData] = useState<ShippingInfoForm | null>(null)
  const [loading, setLoading] = useState(false)
  const [error, setError] = useState<string | null>(null)
  const [fieldErrors, setFieldErrors] = useState<Record<string, string> | null>(null)
  const [result, setResult] = useState<CalculateTariffResponse | null>(null)

  useEffect(() => {
    setMounted(true)
  }, [])

  useEffect(() => {
    if (isLoaded && !isSignedIn) {
      router.push('/sign-in')
    }
  }, [isLoaded, isSignedIn, router])

  const isDark = mounted ? resolvedTheme === 'dark' : true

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

  if (!isSignedIn) {
    return null
  }

  const handleProductInfoSubmit = (data: ProductInfoForm) => {
    setProductData(data)
    setCurrentStep(2)
  }

  const handleShippingInfoSubmit = async (data: ShippingInfoForm) => {
    console.log('🚀 Calculate Tariffs button clicked!', data)
    setShippingData(data)
    setError(null)
    setResult(null)
    setFieldErrors(null)

    if (!productData) {
      console.log('❌ No product data found')
      setError('Please complete product information first.')
      return
    }

    try {
      setLoading(true)
      console.log('📦 Product data:', productData)
      console.log('🚢 Shipping data:', data)

      const payload = mapFormsToCalculateTariffRequest(productData, data)
      console.log('📋 API payload:', payload)

      console.log('🌐 Calling backend API...')
      const resp = await api.calculateTariff(payload)
      console.log('✅ Backend response:', resp)

      setResult(resp)
      setCurrentStep(3)
    } catch (e: any) {
      console.log('❌ Error occurred:', e)
      const message = e?.message || 'Failed to calculate tariff'
      setError(message)
      if (e?.fieldErrors) {
        setFieldErrors(e.fieldErrors)
      }
    } finally {
      setLoading(false)
    }
  }

  const handleBackToProductInfo = () => {
    setCurrentStep(1)
  }

  const steps = [
    { number: 1, title: 'Product Info', completed: productData !== null },
    { number: 2, title: 'Shipping Info', completed: shippingData !== null },
    { number: 3, title: 'Calculate', completed: !!result },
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
      <div className="container mx-auto px-4 py-8" style={{ maxWidth: '1000px', margin: '0 auto', padding: '2rem 1rem' }}>
        
        {/* Header */}
        <div className="mb-8" style={{ marginBottom: '2rem' }}>
          <h1 
            className="text-4xl font-bold mb-2"
            style={{ fontSize: '2.25rem', fontWeight: 'bold', color: '#06b6d4', marginBottom: '0.5rem' }}
          >
            Tariff Calculator
          </h1>
          <p style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>
            Get accurate tariff calculations for your international shipments
          </p>
        </div>

        {/* Progress Steps */}
        <div className="mb-8" style={{ marginBottom: '2rem' }}>
          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '1rem' }}>
            {steps.map((step, index) => (
              <div key={step.number} style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                  <div 
                    style={{
                      width: '2.5rem',
                      height: '2.5rem',
                      borderRadius: '50%',
                      backgroundColor: step.completed ? '#10b981' : (currentStep === step.number ? '#06b6d4' : (isDark ? '#374151' : '#e5e7eb')),
                      display: 'flex',
                      alignItems: 'center',
                      justifyContent: 'center',
                      color: step.completed || currentStep === step.number ? '#ffffff' : (isDark ? '#9ca3af' : '#6b7280'),
                      fontSize: '0.875rem',
                      fontWeight: '600'
                    }}
                  >
                    {step.completed ? <CheckCircle style={{ width: '1.25rem', height: '1.25rem' }} /> : step.number}
                  </div>
                  <span 
                    style={{ 
                      fontSize: '0.875rem', 
                      fontWeight: '500',
                      color: step.completed || currentStep === step.number ? '#06b6d4' : (isDark ? '#9ca3af' : '#6b7280')
                    }}
                  >
                    {step.title}
                  </span>
                </div>
                {index < steps.length - 1 && (
                  <ArrowRight 
                    style={{ 
                      width: '1rem', 
                      height: '1rem', 
                      color: isDark ? '#374151' : '#e5e7eb' 
                    }} 
                  />
                )}
              </div>
            ))}
          </div>
        </div>

        {/* Form Content */}
        <div>
          {currentStep === 1 && (
            <ProductInfoFormComponent 
              onSubmit={handleProductInfoSubmit}
              initialData={productData || undefined}
            />
          )}

          {currentStep === 2 && (
            <ShippingInfoFormComponent 
              onSubmit={handleShippingInfoSubmit}
              onBack={handleBackToProductInfo}
              initialData={shippingData || undefined}
            />
          )}
        </div>

        {/* Loading / Error */}
        {(loading || error || fieldErrors) && (
          <div
            className="mt-6 p-4 rounded"
            style={{
              marginTop: '1.5rem',
              backgroundColor: isDark ? '#111827' : '#f3f4f6',
              border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            }}
          >
            {loading && (
              <div style={{ color: isDark ? '#ffffff' : '#1f2937' }}>
                Calculating...
              </div>
            )}
            {error && (
              <div style={{ color: '#ef4444' }}>
                {error}
              </div>
            )}
            {fieldErrors && (
              <div style={{ marginTop: '0.5rem' }}>
                <div style={{ color: isDark ? '#fca5a5' : '#b91c1c', fontWeight: 600 }}>Validation errors:</div>
                <ul style={{ marginTop: '0.25rem', paddingLeft: '1rem', color: isDark ? '#fca5a5' : '#b91c1c' }}>
                  {Object.entries(fieldErrors).map(([field, msg]) => (
                    <li key={field}><strong>{field}</strong>: {msg}</li>
                  ))}
                </ul>
              </div>
            )}
          </div>
        )}

        {/* Summary (if both forms completed) */}
        {productData && currentStep >= 2 && (
          <div 
            className="mt-8 p-4 rounded-lg border"
            style={{
              marginTop: '2rem',
              padding: '1rem',
              borderRadius: '0.5rem',
              border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
              backgroundColor: isDark ? '#374151' : '#f9fafb'
            }}
          >
            <h3 
              style={{ 
                fontSize: '1.125rem', 
                fontWeight: '600', 
                color: isDark ? '#ffffff' : '#1f2937',
                marginBottom: '0.5rem'
              }}
            >
              Product Summary
            </h3>
            <p style={{ fontSize: '0.875rem', color: isDark ? '#d1d5db' : '#6b7280' }}>
              <strong>{productData.productName}</strong> • {productData.value} {productData.currency} • {productData.weight} {productData.weightUnit}
            </p>
          </div>
        )}

        {/* Result */}
        {result && currentStep === 3 && (
          <div
            className="mt-8 p-4 rounded-lg border"
            style={{
              marginTop: '2rem',
              padding: '1rem',
              borderRadius: '0.5rem',
              border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
              backgroundColor: isDark ? '#111827' : '#ffffff',
            }}
          >
            <h3
              style={{
                fontSize: '1.25rem',
                fontWeight: 700,
                color: isDark ? '#ffffff' : '#111827',
                marginBottom: '0.75rem',
              }}
            >
              Calculation Result
            </h3>
            <div style={{ display: 'grid', gridTemplateColumns: 'repeat(2, minmax(0, 1fr))', gap: '0.75rem' }}>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>HTS Code:</span> {result.htsCode}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Agreement:</span> {result.agreement}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Rate Type:</span> {result.rateTypeCode}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Customs Value:</span> {result.customsValue.toFixed ? result.customsValue.toFixed(2) : result.customsValue}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Ad Valorem:</span> {result.adValPortion}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Specific:</span> {result.specificPortion}</div>
              <div><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>MPF:</span> {result.mpfPortion}</div>
              <div style={{ fontWeight: 700 }}><span style={{ color: isDark ? '#9ca3af' : '#6b7280' }}>Total Duty:</span> {result.totalDuty}</div>
            </div>
          </div>
        )}
      </div>
    </div>
  )
}
