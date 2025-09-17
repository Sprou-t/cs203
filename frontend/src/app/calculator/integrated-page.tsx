'use client'

import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { DynamicTariffForm } from '@/features/tariff-calculator/components/dynamic-tariff-form'
import { ShippingInfoFormComponent } from '@/features/tariff-calculator/components/shipping-info-form'
import { ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'
import { CheckCircle, ArrowRight, ArrowLeft, Calculator, Truck } from 'lucide-react'
import { api, type CalculateTariffResponse } from '@/lib/api-client'
import { mapFormsToCalculateTariffRequest } from '@/features/tariff-calculator/utils/mappers'
import { mapDynamicFormToSchemas, type DynamicTariffForm as DynamicFormData } from '@/features/tariff-calculator/utils/dynamic-form-mapper'

export default function IntegratedCalculatorPage() {
    const { isSignedIn, isLoaded } = useUser()
    const router = useRouter()
    const { resolvedTheme } = useTheme()
    const [mounted, setMounted] = useState(false)
    const [currentStep, setCurrentStep] = useState(1)
    const [dynamicFormData, setDynamicFormData] = useState<DynamicFormData | null>(null)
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
                className="flex items-center justify-center min-h-screen"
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

    const handleDynamicFormSubmit = (data: DynamicFormData) => {
        console.log('🎯 Dynamic form submitted:', data)
        setDynamicFormData(data)
        setCurrentStep(2)
    }

    const handleShippingInfoSubmit = async (data: ShippingInfoForm) => {
        console.log('🚀 Calculate Tariffs button clicked!', data)
        setShippingData(data)
        setError(null)
        setResult(null)
        setFieldErrors(null)

        if (!dynamicFormData) {
            console.log('❌ No dynamic form data found')
            setError('Please complete product information first.')
            return
        }

        try {
            setLoading(true)
            console.log('📦 Dynamic form data:', dynamicFormData)
            console.log('🚢 Shipping data:', data)

            // Convert dynamic form data to old schema format
            const { productInfo, shippingInfo } = mapDynamicFormToSchemas(dynamicFormData)

            // Use the provided shipping data instead of the mapped default
            const finalShippingInfo = { ...shippingInfo, ...data }

            const payload = mapFormsToCalculateTariffRequest(productInfo, finalShippingInfo)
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

    const handleBackToDynamicForm = () => {
        setCurrentStep(1)
    }

    const steps = [
        { number: 1, title: 'Product Classification', completed: dynamicFormData !== null, icon: Calculator },
        { number: 2, title: 'Shipping Terms', completed: shippingData !== null, icon: Truck },
        { number: 3, title: 'Duty Calculation', completed: !!result, icon: CheckCircle },
    ]

    return (
        <div
            className="min-h-screen"
            style={{
                minHeight: '100vh',
                backgroundColor: isDark ? '#111827' : '#f9fafb',
                transition: 'all 0.3s ease'
            }}
        >
            <div className="container px-4 py-8 mx-auto" style={{ maxWidth: '1000px', margin: '0 auto', padding: '2rem 1rem' }}>

                {/* Header */}
                <div className="mb-8" style={{ marginBottom: '2rem', textAlign: 'center' }}>
                    <h1
                        className="mb-2 text-4xl font-bold"
                        style={{ fontSize: '2.5rem', fontWeight: 'bold', color: '#06b6d4', marginBottom: '0.5rem' }}
                    >
                        Smart Tariff Calculator
                    </h1>
                    <p style={{
                        color: isDark ? '#9ca3af' : '#6b7280',
                        fontSize: '1.125rem',
                        maxWidth: '600px',
                        margin: '0 auto'
                    }}>
                        Calculate import duties and fees for your international shipments with our intelligent form that adapts to your product type
                    </p>
                </div>

                {/* Progress Steps */}
                <div className="mb-8" style={{ marginBottom: '2rem' }}>
                    <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', gap: '1rem', flexWrap: 'wrap' }}>
                        {steps.map((step, index) => (
                            <div key={step.number} style={{ display: 'flex', alignItems: 'center', gap: '1rem' }}>
                                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                                    <div
                                        style={{
                                            width: '3rem',
                                            height: '3rem',
                                            borderRadius: '50%',
                                            backgroundColor: step.completed ? '#10b981' : (currentStep === step.number ? '#06b6d4' : (isDark ? '#374151' : '#e5e7eb')),
                                            display: 'flex',
                                            alignItems: 'center',
                                            justifyContent: 'center',
                                            color: step.completed || currentStep === step.number ? '#ffffff' : (isDark ? '#9ca3af' : '#6b7280'),
                                            fontSize: '0.875rem',
                                            fontWeight: '600',
                                            transition: 'all 0.3s ease'
                                        }}
                                    >
                                        {step.completed ? (
                                            <CheckCircle style={{ width: '1.5rem', height: '1.5rem' }} />
                                        ) : (
                                            <step.icon style={{ width: '1.5rem', height: '1.5rem' }} />
                                        )}
                                    </div>
                                    <div style={{ textAlign: 'left' }}>
                                        <div
                                            style={{
                                                fontSize: '0.875rem',
                                                fontWeight: '600',
                                                color: step.completed || currentStep === step.number ? '#06b6d4' : (isDark ? '#9ca3af' : '#6b7280')
                                            }}
                                        >
                                            {step.title}
                                        </div>
                                        <div style={{
                                            fontSize: '0.75rem',
                                            color: isDark ? '#6b7280' : '#9ca3af',
                                            marginTop: '0.125rem'
                                        }}>
                                            {step.number === 1 && 'HTS code, countries, value, quantities'}
                                            {step.number === 2 && 'Shipping method, incoterms'}
                                            {step.number === 3 && 'Import duty & fee breakdown'}
                                        </div>
                                    </div>
                                </div>
                                {index < steps.length - 1 && (
                                    <ArrowRight
                                        style={{
                                            width: '1.25rem',
                                            height: '1.25rem',
                                            color: isDark ? '#374151' : '#d1d5db',
                                            flexShrink: 0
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
                        <div style={{
                            backgroundColor: isDark ? '#1f2937' : '#ffffff',
                            borderRadius: '1rem',
                            padding: '0.5rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            boxShadow: '0 4px 6px rgba(0, 0, 0, 0.05)'
                        }}>
                            <DynamicTariffForm
                                onSubmit={handleDynamicFormSubmit}
                                initialData={dynamicFormData || {}}
                            />
                        </div>
                    )}

                    {currentStep === 2 && (
                        <div style={{
                            backgroundColor: isDark ? '#1f2937' : '#ffffff',
                            borderRadius: '1rem',
                            padding: '1.5rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            boxShadow: '0 4px 6px rgba(0, 0, 0, 0.05)'
                        }}>
                            <ShippingInfoFormComponent
                                onSubmit={handleShippingInfoSubmit}
                                onBack={handleBackToDynamicForm}
                                initialData={shippingData || undefined}
                            />
                        </div>
                    )}
                </div>

                {/* Loading / Error */}
                {(loading || error || fieldErrors) && (
                    <div
                        className="p-4 mt-6 rounded-lg"
                        style={{
                            marginTop: '1.5rem',
                            padding: '1rem',
                            borderRadius: '0.75rem',
                            backgroundColor: isDark ? '#1f2937' : '#ffffff',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            boxShadow: '0 2px 4px rgba(0, 0, 0, 0.05)'
                        }}
                    >
                        {loading && (
                            <div style={{
                                color: isDark ? '#ffffff' : '#1f2937',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.75rem'
                            }}>
                                <div style={{
                                    width: '1.25rem',
                                    height: '1.25rem',
                                    border: '2px solid',
                                    borderColor: '#06b6d4',
                                    borderTopColor: 'transparent',
                                    borderRadius: '50%',
                                    animation: 'spin 1s linear infinite'
                                }} />
                                Calculating tariff with optimal duty selection...
                            </div>
                        )}
                        {error && (
                            <div style={{
                                color: '#ef4444',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem'
                            }}>
                                <span style={{
                                    fontSize: '1.25rem'
                                }}>⚠️</span>
                                {error}
                            </div>
                        )}
                        {fieldErrors && (
                            <div style={{ marginTop: '0.5rem' }}>
                                <div style={{ color: isDark ? '#fca5a5' : '#b91c1c', fontWeight: 600 }}>Validation errors:</div>
                                <ul style={{ marginTop: '0.5rem', paddingLeft: '1rem', color: isDark ? '#fca5a5' : '#b91c1c' }}>
                                    {Object.entries(fieldErrors).map(([field, msg]) => (
                                        <li key={field} style={{ marginBottom: '0.25rem' }}>
                                            <strong>{field}</strong>: {msg}
                                        </li>
                                    ))}
                                </ul>
                            </div>
                        )}
                    </div>
                )}

                {/* Product Summary (if dynamic form completed) */}
                {dynamicFormData && currentStep >= 2 && (
                    <div
                        className="p-4 mt-8 border rounded-lg"
                        style={{
                            marginTop: '1.5rem',
                            padding: '1.5rem',
                            borderRadius: '0.75rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            backgroundColor: isDark ? '#374151' : '#f8fafc'
                        }}
                    >
                        <h3
                            style={{
                                fontSize: '1.125rem',
                                fontWeight: '600',
                                color: isDark ? '#ffffff' : '#1f2937',
                                marginBottom: '1rem',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem'
                            }}
                        >
                            <Calculator style={{ width: '1.25rem', height: '1.25rem', color: '#06b6d4' }} />
                            Product Summary
                        </h3>
                        <div style={{
                            display: 'grid',
                            gridTemplateColumns: 'repeat(auto-fit, minmax(200px, 1fr))',
                            gap: '1rem',
                            fontSize: '0.875rem'
                        }}>
                            <div>
                                <span style={{ color: isDark ? '#9ca3af' : '#6b7280', fontWeight: '500' }}>Product:</span>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                    {dynamicFormData.productName || 'Not specified'}
                                </div>
                            </div>
                            <div>
                                <span style={{ color: isDark ? '#9ca3af' : '#6b7280', fontWeight: '500' }}>Trade Route:</span>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                    {dynamicFormData.exportCountry} → {dynamicFormData.importCountry}
                                </div>
                            </div>
                            <div>
                                <span style={{ color: isDark ? '#9ca3af' : '#6b7280', fontWeight: '500' }}>HTS Code:</span>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                    {dynamicFormData.htsCode}
                                </div>
                            </div>
                            <div>
                                <span style={{ color: isDark ? '#9ca3af' : '#6b7280', fontWeight: '500' }}>Customs Value:</span>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                    ${parseFloat(dynamicFormData.customsValue).toLocaleString()}
                                </div>
                            </div>
                            {dynamicFormData.quantity && (
                                <div>
                                    <span style={{ color: isDark ? '#9ca3af' : '#6b7280', fontWeight: '500' }}>Quantity:</span>
                                    <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                        {dynamicFormData.quantity} {dynamicFormData.quantity2 ? `+ ${dynamicFormData.quantity2}` : ''}
                                    </div>
                                </div>
                            )}
                        </div>
                    </div>
                )}

                {/* Result */}
                {result && currentStep === 3 && (
                    <div
                        className="p-6 mt-8 border rounded-lg"
                        style={{
                            marginTop: '2rem',
                            padding: '2rem',
                            borderRadius: '1rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            backgroundColor: isDark ? '#1f2937' : '#ffffff',
                            boxShadow: '0 4px 6px rgba(0, 0, 0, 0.07)'
                        }}
                    >
                        <h3
                            style={{
                                fontSize: '1.5rem',
                                fontWeight: 700,
                                color: isDark ? '#ffffff' : '#111827',
                                marginBottom: '1.5rem',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.75rem'
                            }}
                        >
                            <CheckCircle style={{ width: '1.75rem', height: '1.75rem', color: '#10b981' }} />
                            Tariff Calculation Result
                        </h3>
                        <div style={{
                            display: 'grid',
                            gridTemplateColumns: 'repeat(auto-fit, minmax(250px, 1fr))',
                            gap: '1rem',
                            marginBottom: '1.5rem'
                        }}>
                            <div style={{
                                padding: '1rem',
                                backgroundColor: isDark ? '#374151' : '#f8fafc',
                                borderRadius: '0.5rem'
                            }}>
                                <div style={{ color: isDark ? '#9ca3af' : '#6b7280', fontSize: '0.875rem', marginBottom: '0.25rem' }}>HTS Code</div>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>{result.htsCode}</div>
                            </div>
                            <div style={{
                                padding: '1rem',
                                backgroundColor: isDark ? '#374151' : '#f8fafc',
                                borderRadius: '0.5rem'
                            }}>
                                <div style={{ color: isDark ? '#9ca3af' : '#6b7280', fontSize: '0.875rem', marginBottom: '0.25rem' }}>Agreement</div>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>{result.agreement}</div>
                            </div>
                            <div style={{
                                padding: '1rem',
                                backgroundColor: isDark ? '#374151' : '#f8fafc',
                                borderRadius: '0.5rem'
                            }}>
                                <div style={{ color: isDark ? '#9ca3af' : '#6b7280', fontSize: '0.875rem', marginBottom: '0.25rem' }}>Rate Type</div>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>{result.rateTypeCode}</div>
                            </div>
                            <div style={{
                                padding: '1rem',
                                backgroundColor: isDark ? '#374151' : '#f8fafc',
                                borderRadius: '0.5rem'
                            }}>
                                <div style={{ color: isDark ? '#9ca3af' : '#6b7280', fontSize: '0.875rem', marginBottom: '0.25rem' }}>Customs Value</div>
                                <div style={{ color: isDark ? '#ffffff' : '#1f2937', fontWeight: '600' }}>
                                    ${typeof result.customsValue === 'number' ? result.customsValue.toFixed(2) : result.customsValue}
                                </div>
                            </div>
                        </div>

                        {/* Duty Breakdown */}
                        <div style={{
                            padding: '1.5rem',
                            backgroundColor: isDark ? '#065f46' : '#ecfdf5',
                            borderRadius: '0.75rem',
                            border: `1px solid ${isDark ? '#047857' : '#10b981'}`
                        }}>
                            <h4 style={{
                                fontSize: '1.125rem',
                                fontWeight: '600',
                                color: isDark ? '#d1fae5' : '#047857',
                                marginBottom: '1rem'
                            }}>
                                Duty Breakdown
                            </h4>
                            <div style={{
                                display: 'grid',
                                gridTemplateColumns: 'repeat(auto-fit, minmax(150px, 1fr))',
                                gap: '0.75rem'
                            }}>
                                <div>
                                    <span style={{ color: isDark ? '#a7f3d0' : '#059669', fontSize: '0.875rem' }}>Ad Valorem:</span>
                                    <div style={{ color: isDark ? '#ffffff' : '#047857', fontWeight: '600' }}>{result.adValPortion}</div>
                                </div>
                                <div>
                                    <span style={{ color: isDark ? '#a7f3d0' : '#059669', fontSize: '0.875rem' }}>Specific:</span>
                                    <div style={{ color: isDark ? '#ffffff' : '#047857', fontWeight: '600' }}>{result.specificPortion}</div>
                                </div>
                                <div>
                                    <span style={{ color: isDark ? '#a7f3d0' : '#059669', fontSize: '0.875rem' }}>MPF:</span>
                                    <div style={{ color: isDark ? '#ffffff' : '#047857', fontWeight: '600' }}>{result.mpfPortion}</div>
                                </div>
                                <div style={{
                                    padding: '0.75rem',
                                    backgroundColor: isDark ? '#047857' : '#ffffff',
                                    borderRadius: '0.5rem',
                                    border: `1px solid ${isDark ? '#10b981' : '#047857'}`
                                }}>
                                    <span style={{ color: isDark ? '#a7f3d0' : '#047857', fontSize: '0.875rem', fontWeight: '600' }}>Total Duty:</span>
                                    <div style={{
                                        color: isDark ? '#ffffff' : '#047857',
                                        fontWeight: '700',
                                        fontSize: '1.25rem'
                                    }}>
                                        {result.totalDuty}
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                )}
            </div>

            {/* CSS for spinner animation */}
            <style jsx>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
      `}</style>
        </div>
    )
}