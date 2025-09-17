'use client'

import { useState } from 'react'
import { DynamicTariffForm } from './dynamic-tariff-form'
import { CheckCircle, ArrowRight, Package, Scale, DollarSign } from 'lucide-react'

interface FormData {
    importCountry: string
    exportCountry: string
    htsCode: string
    customsValue: string
    quantity?: string
    quantity2?: string
    productName?: string
    productDescription?: string
}

export function DynamicFormDemo() {
    const [isSubmitted, setIsSubmitted] = useState(false)
    const [submittedData, setSubmittedData] = useState<FormData | null>(null)

    const handleSubmit = (data: FormData) => {
        console.log('Form submitted with data:', data)
        setSubmittedData(data)
        setIsSubmitted(true)

        // Reset after 3 seconds to allow for another demo
        setTimeout(() => {
            setIsSubmitted(false)
            setSubmittedData(null)
        }, 5000)
    }

    return (
        <div style={{
            minHeight: '100vh',
            backgroundColor: '#f9fafb',
            padding: '2rem 1rem',
            fontFamily: 'system-ui, -apple-system, sans-serif'
        }}>
            <div style={{
                maxWidth: '1200px',
                margin: '0 auto'
            }}>
                {/* Header */}
                <div style={{
                    textAlign: 'center',
                    marginBottom: '3rem'
                }}>
                    <h1 style={{
                        fontSize: '2.5rem',
                        fontWeight: '700',
                        color: '#1f2937',
                        marginBottom: '1rem'
                    }}>
                        Smart Tariff Calculator
                    </h1>
                    <p style={{
                        fontSize: '1.125rem',
                        color: '#6b7280',
                        maxWidth: '600px',
                        margin: '0 auto',
                        lineHeight: '1.6'
                    }}>
                        Experience our progressive disclosure form that adapts to your product classification
                        and automatically sets quantity units based on HTS code requirements.
                    </p>
                </div>

                {/* Features Grid */}
                <div style={{
                    display: 'grid',
                    gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))',
                    gap: '1.5rem',
                    marginBottom: '3rem'
                }}>
                    <div style={{
                        backgroundColor: '#ffffff',
                        borderRadius: '0.75rem',
                        padding: '1.5rem',
                        border: '1px solid #e5e7eb',
                        boxShadow: '0 1px 3px rgba(0, 0, 0, 0.1)'
                    }}>
                        <Package style={{ width: '2rem', height: '2rem', color: '#06b6d4', marginBottom: '1rem' }} />
                        <h3 style={{ fontSize: '1.125rem', fontWeight: '600', color: '#1f2937', marginBottom: '0.5rem' }}>
                            Progressive Disclosure
                        </h3>
                        <p style={{ fontSize: '0.875rem', color: '#6b7280', lineHeight: '1.5' }}>
                            Quantity fields appear only after HTS code selection, reducing cognitive load and form complexity.
                        </p>
                    </div>

                    <div style={{
                        backgroundColor: '#ffffff',
                        borderRadius: '0.75rem',
                        padding: '1.5rem',
                        border: '1px solid #e5e7eb',
                        boxShadow: '0 1px 3px rgba(0, 0, 0, 0.1)'
                    }}>
                        <Scale style={{ width: '2rem', height: '2rem', color: '#10b981', marginBottom: '1rem' }} />
                        <h3 style={{ fontSize: '1.125rem', fontWeight: '600', color: '#1f2937', marginBottom: '0.5rem' }}>
                            Auto-Set Units
                        </h3>
                        <p style={{ fontSize: '0.875rem', color: '#6b7280', lineHeight: '1.5' }}>
                            Quantity units are automatically determined from HTS code metadata, eliminating guesswork.
                        </p>
                    </div>

                    <div style={{
                        backgroundColor: '#ffffff',
                        borderRadius: '0.75rem',
                        padding: '1.5rem',
                        border: '1px solid #e5e7eb',
                        boxShadow: '0 1px 3px rgba(0, 0, 0, 0.1)'
                    }}>
                        <DollarSign style={{ width: '2rem', height: '2rem', color: '#f59e0b', marginBottom: '1rem' }} />
                        <h3 style={{ fontSize: '1.125rem', fontWeight: '600', color: '#1f2937', marginBottom: '0.5rem' }}>
                            Smart Validation
                        </h3>
                        <p style={{ fontSize: '0.875rem', color: '#6b7280', lineHeight: '1.5' }}>
                            Context-aware validation that adapts based on product requirements and tariff calculation needs.
                        </p>
                    </div>
                </div>

                {/* Main Form */}
                <div style={{
                    display: 'grid',
                    gridTemplateColumns: '1fr',
                    gap: '2rem',
                    alignItems: 'start'
                }}>
                    <div>
                        <DynamicTariffForm
                            onSubmit={handleSubmit}
                            initialData={{}}
                        />

                        {/* Demo Instructions */}
                        <div style={{
                            backgroundColor: '#ffffff',
                            borderRadius: '0.75rem',
                            padding: '1.5rem',
                            marginTop: '1.5rem',
                            border: '1px solid #e5e7eb',
                            boxShadow: '0 1px 3px rgba(0, 0, 0, 0.1)'
                        }}>
                            <h3 style={{
                                fontSize: '1.125rem',
                                fontWeight: '600',
                                color: '#1f2937',
                                marginBottom: '1rem',
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem'
                            }}>
                                <ArrowRight style={{ width: '1.25rem', height: '1.25rem', color: '#06b6d4' }} />
                                Try These Demo Steps
                            </h3>

                            <ol style={{
                                listStyle: 'none',
                                padding: 0,
                                margin: 0
                            }}>
                                <li style={{
                                    display: 'flex',
                                    alignItems: 'flex-start',
                                    gap: '0.75rem',
                                    marginBottom: '1rem',
                                    padding: '0.75rem',
                                    backgroundColor: '#f9fafb',
                                    borderRadius: '0.5rem'
                                }}>
                                    <span style={{
                                        width: '1.5rem',
                                        height: '1.5rem',
                                        backgroundColor: '#06b6d4',
                                        color: '#ffffff',
                                        borderRadius: '50%',
                                        display: 'flex',
                                        alignItems: 'center',
                                        justifyContent: 'center',
                                        fontSize: '0.75rem',
                                        fontWeight: '600',
                                        flexShrink: 0
                                    }}>
                                        1
                                    </span>
                                    <div>
                                        <strong style={{ color: '#1f2937' }}>Click &ldquo;Fill Test Data&rdquo;</strong>
                                        <div style={{ fontSize: '0.875rem', color: '#6b7280', marginTop: '0.25rem' }}>
                                            Watch how the form populates with sample coffee import data
                                        </div>
                                    </div>
                                </li>

                                <li style={{
                                    display: 'flex',
                                    alignItems: 'flex-start',
                                    gap: '0.75rem',
                                    marginBottom: '1rem',
                                    padding: '0.75rem',
                                    backgroundColor: '#f9fafb',
                                    borderRadius: '0.5rem'
                                }}>
                                    <span style={{
                                        width: '1.5rem',
                                        height: '1.5rem',
                                        backgroundColor: '#10b981',
                                        color: '#ffffff',
                                        borderRadius: '50%',
                                        display: 'flex',
                                        alignItems: 'center',
                                        justifyContent: 'center',
                                        fontSize: '0.75rem',
                                        fontWeight: '600',
                                        flexShrink: 0
                                    }}>
                                        2
                                    </span>
                                    <div>
                                        <strong style={{ color: '#1f2937' }}>Observe Progressive Disclosure</strong>
                                        <div style={{ fontSize: '0.875rem', color: '#6b7280', marginTop: '0.25rem' }}>
                                            Notice how the quantity section appears with smooth animation after HTS selection
                                        </div>
                                    </div>
                                </li>

                                <li style={{
                                    display: 'flex',
                                    alignItems: 'flex-start',
                                    gap: '0.75rem',
                                    padding: '0.75rem',
                                    backgroundColor: '#f9fafb',
                                    borderRadius: '0.5rem'
                                }}>
                                    <span style={{
                                        width: '1.5rem',
                                        height: '1.5rem',
                                        backgroundColor: '#f59e0b',
                                        color: '#ffffff',
                                        borderRadius: '50%',
                                        display: 'flex',
                                        alignItems: 'center',
                                        justifyContent: 'center',
                                        fontSize: '0.75rem',
                                        fontWeight: '600',
                                        flexShrink: 0
                                    }}>
                                        3
                                    </span>
                                    <div>
                                        <strong style={{ color: '#1f2937' }}>Check Auto-Set Units</strong>
                                        <div style={{ fontSize: '0.875rem', color: '#6b7280', marginTop: '0.25rem' }}>
                                            See how quantity units (KG, PCS) are automatically determined from the HTS code
                                        </div>
                                    </div>
                                </li>
                            </ol>
                        </div>
                    </div>
                </div>

                {/* Success Message */}
                {isSubmitted && (
                    <div style={{
                        position: 'fixed',
                        top: '2rem',
                        right: '2rem',
                        backgroundColor: '#10b981',
                        color: '#ffffff',
                        padding: '1rem 1.5rem',
                        borderRadius: '0.75rem',
                        boxShadow: '0 10px 25px rgba(0, 0, 0, 0.1)',
                        zIndex: 1000,
                        display: 'flex',
                        alignItems: 'center',
                        gap: '0.75rem',
                        animation: 'slideIn 0.3s ease-out'
                    }}>
                        <CheckCircle style={{ width: '1.25rem', height: '1.25rem' }} />
                        <div>
                            <div style={{ fontWeight: '600', marginBottom: '0.25rem' }}>
                                Form Submitted Successfully!
                            </div>
                            <div style={{ fontSize: '0.875rem', opacity: 0.9 }}>
                                Data: {submittedData?.htsCode} - ${submittedData?.customsValue}
                            </div>
                        </div>
                    </div>
                )}
            </div>

            {/* CSS Animations */}
            <style jsx>{`
        @keyframes slideIn {
          from {
            opacity: 0;
            transform: translateX(100%);
          }
          to {
            opacity: 1;
            transform: translateX(0);
          }
        }
      `}</style>
        </div>
    )
}