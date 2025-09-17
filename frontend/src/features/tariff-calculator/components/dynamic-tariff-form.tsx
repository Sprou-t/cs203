'use client'

import { useForm } from 'react-hook-form'
import { zodResolver } from '@hookform/resolvers/zod'
import { useState, useEffect } from 'react'
import { useTheme } from 'next-themes'
import {
    Package,
    DollarSign,
    MapPin,
    Hash,
    Info,
    CheckCircle,
    AlertCircle,
    Scale,
    ArrowRight
} from 'lucide-react'
import { HtsAutocomplete } from './hts-autocomplete'
import { z } from 'zod'

// Enhanced schema for dynamic form
const dynamicTariffSchema = z.object({
    // Core required fields
    importCountry: z.string().min(1, 'Import country is required'),
    exportCountry: z.string().min(1, 'Export country is required'),
    htsCode: z.string().min(1, 'HTS code is required'),
    customsValue: z.string().optional(), // Made optional - conditionally validated

    // Dynamic quantity fields (optional, shown based on HTS requirements)
    quantity: z.string().optional(),
    quantity2: z.string().optional(),

    // Optional fields for better HTS suggestions (with length limits for performance)
    productName: z.string().max(50, 'Product name too long (max 50 characters)').optional(),
    productDescription: z.string().max(200, 'Product description too long (max 200 characters)').optional(),
})

type DynamicTariffForm = z.infer<typeof dynamicTariffSchema>

interface HtsCodeDetails {
    htsCode: string
    description: string
    quantity1Code?: string
    quantity2Code?: string
    countryCode: string
}

// Backend API Response interfaces
interface RateTypeDetails {
    rateTypeCode: string
    needsQuantity1: boolean
    needsQuantity2: boolean
    needsCustomsValue: boolean
}

interface CountryApiResponse {
    id: number
    iso3: string
    name: string
}

interface HtsDetailsApiResponse {
    htsCode: string
    briefDescription: string
    quantity1Code?: string
    quantity2Code?: string
    availableRateTypes: RateTypeDetails[]
}

interface QuantityRequirement {
    needsQuantity1: boolean
    needsQuantity2: boolean
    needsCustomsValue: boolean
    quantity1Label: string
    quantity2Label: string
    quantity1Unit: string
    quantity2Unit: string
    rateTypeInfo?: string
}

interface DynamicTariffFormProps {
    onSubmit: (data: DynamicTariffForm) => void
    initialData?: Partial<DynamicTariffForm>
}

export function DynamicTariffForm({ onSubmit, initialData }: DynamicTariffFormProps) {
    const { resolvedTheme } = useTheme()
    const [mounted, setMounted] = useState(false)
    const [selectedHts, setSelectedHts] = useState<HtsCodeDetails | null>(null)
    const [quantityReqs, setQuantityReqs] = useState<QuantityRequirement>({
        needsQuantity1: false,
        needsQuantity2: false,
        needsCustomsValue: true,
        quantity1Label: 'Primary Quantity',
        quantity2Label: 'Secondary Quantity',
        quantity1Unit: 'units',
        quantity2Unit: 'units'
    })
    const [isLoadingHts, setIsLoadingHts] = useState(false)

    useEffect(() => {
        setMounted(true)
    }, [])

    const isDark = mounted ? resolvedTheme === 'dark' : true

    const {
        register,
        handleSubmit,
        formState: { errors, isSubmitting },
        setValue,
        watch,
        setError,
        clearErrors
    } = useForm<DynamicTariffForm>({
        resolver: zodResolver(dynamicTariffSchema),
        defaultValues: initialData
    })

    // Custom submit handler with conditional validation
    const handleFormSubmit = (data: DynamicTariffForm) => {
        // Clear any previous errors
        clearErrors()

        // Validate customs value if needed
        if (quantityReqs.needsCustomsValue && (!data.customsValue || data.customsValue.trim() === '')) {
            setError('customsValue', {
                type: 'manual',
                message: 'Customs value is required for duty and MPF calculation'
            })
            return
        }

        // Validate quantity fields if needed
        if (quantityReqs.needsQuantity1 && (!data.quantity || data.quantity.trim() === '')) {
            setError('quantity', {
                type: 'manual',
                message: `${quantityReqs.quantity1Label} is required`
            })
            return
        }

        if (quantityReqs.needsQuantity2 && (!data.quantity2 || data.quantity2.trim() === '')) {
            setError('quantity2', {
                type: 'manual',
                message: `${quantityReqs.quantity2Label} is required`
            })
            return
        }

        // Submit the form
        onSubmit(data)
    }

    const watchedValues = watch()
    const htsCode = watchedValues.htsCode || ''
    const importCountry = watchedValues.importCountry || ''
    const exportCountry = watchedValues.exportCountry || ''

    // Countries state - loaded from API
    const [countries, setCountries] = useState<Array<{ value: string, label: string }>>([])
    const [isLoadingCountries, setIsLoadingCountries] = useState(false)

    // Load countries from backend API
    useEffect(() => {
        const fetchCountries = async () => {
            setIsLoadingCountries(true)
            try {
                const response = await fetch('http://localhost:8080/api/countries')
                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`)
                }

                const countriesData: CountryApiResponse[] = await response.json()

                // Transform to dropdown format using backend ISO3 sorting
                const formattedCountries = countriesData.map((country) => ({
                    value: country.iso3,
                    label: `${country.iso3} - ${country.name}`
                }))

                setCountries(formattedCountries)
            } catch (error) {
                console.error('Failed to fetch countries:', error)
                // Fallback to basic countries if API fails (sorted by ISO3)
                setCountries([
                    { value: 'AFG', label: 'AFG - Afghanistan' },
                    { value: 'BRA', label: 'BRA - Brazil' },
                    { value: 'CAN', label: 'CAN - Canada' },
                    { value: 'CHN', label: 'CHN - China' },
                    { value: 'DEU', label: 'DEU - Germany' },
                    { value: 'USA', label: 'USA - United States' },
                ])
            } finally {
                setIsLoadingCountries(false)
            }
        }

        fetchCountries()
    }, [])

    useEffect(() => {
        const fetchHtsDetails = async (code: string, importCountry: string, exportCountry: string) => {
            setIsLoadingHts(true)
            try {
                // Call the real backend API
                const response = await fetch('http://localhost:8080/api/tariffs/hts-details', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({
                        htsCode: code,
                        importCountryCode: importCountry,
                        exportCountryCode: exportCountry
                    })
                })

                if (!response.ok) {
                    throw new Error(`HTTP error! status: ${response.status}`)
                }

                const htsDetailsResponse: HtsDetailsApiResponse = await response.json()

                // Convert backend response to frontend format
                const mockHtsDetails = {
                    htsCode: htsDetailsResponse.htsCode,
                    description: htsDetailsResponse.briefDescription,
                    quantity1Code: htsDetailsResponse.quantity1Code,
                    quantity2Code: htsDetailsResponse.quantity2Code,
                    countryCode: importCountry
                }

                setSelectedHts(mockHtsDetails)

                // Use the FIRST available rate type for form rendering
                // In production, you might want to pick the lowest duty rate
                if (htsDetailsResponse.availableRateTypes && htsDetailsResponse.availableRateTypes.length > 0) {
                    const selectedRateType = htsDetailsResponse.availableRateTypes[0]

                    setQuantityReqs({
                        needsQuantity1: selectedRateType.needsQuantity1,
                        needsQuantity2: selectedRateType.needsQuantity2,
                        needsCustomsValue: selectedRateType.needsCustomsValue,
                        quantity1Label: `Primary Quantity${htsDetailsResponse.quantity1Code ? ` (${htsDetailsResponse.quantity1Code})` : ''}`,
                        quantity2Label: `Secondary Quantity${htsDetailsResponse.quantity2Code ? ` (${htsDetailsResponse.quantity2Code})` : ''}`,
                        quantity1Unit: htsDetailsResponse.quantity1Code || 'units',
                        quantity2Unit: htsDetailsResponse.quantity2Code || 'units',
                        rateTypeInfo: getRateTypeDescription(selectedRateType.rateTypeCode)
                    })
                } else {
                    // Fallback if no rate types found
                    setQuantityReqs({
                        needsQuantity1: false,
                        needsQuantity2: false,
                        needsCustomsValue: true,
                        quantity1Label: 'Primary Quantity',
                        quantity2Label: 'Secondary Quantity',
                        quantity1Unit: 'units',
                        quantity2Unit: 'units',
                        rateTypeInfo: 'Unable to determine rate type - please verify HTS code'
                    })
                }

            } catch (error) {
                console.error('Failed to fetch HTS details:', error)

                // Fallback to mock data if API fails
                const mockHtsDetails = {
                    htsCode: code,
                    description: `Product classification for ${code}`,
                    quantity1Code: 'KG',
                    countryCode: importCountry
                }
                setSelectedHts(mockHtsDetails)

                // Use fallback logic
                const requirements = determineQuantityRequirementsFallback(mockHtsDetails)
                setQuantityReqs(requirements)
            } finally {
                setIsLoadingHts(false)
            }
        }

        // Trigger when all required fields are present (minimum 4 characters for HTS)
        if (htsCode && importCountry && exportCountry && htsCode.length >= 7) {
            fetchHtsDetails(htsCode, importCountry, exportCountry)
        } else {
            setSelectedHts(null)
            setQuantityReqs({
                needsQuantity1: false,
                needsQuantity2: false,
                needsCustomsValue: true,
                quantity1Label: 'Primary Quantity',
                quantity2Label: 'Secondary Quantity',
                quantity1Unit: 'units',
                quantity2Unit: 'units'
            })
        }
    }, [htsCode, importCountry, exportCountry])

    // Helper function to get rate type description
    const getRateTypeDescription = (rateTypeCode: string): string => {
        switch (rateTypeCode) {
            case '0': return 'Duty-free product - no duty charged, MPF still applies'
            case '1': return 'Duty calculated based on weight, plus MPF based on value'
            case '2': return 'Duty calculated based on quantity, plus MPF based on value'
            case '3': return 'Duty calculated on both measurements, plus MPF based on value'
            case '4': return 'Duty calculated on both weight and value (compound rate)'
            case '5': return 'Duty calculated on both quantity and value (compound rate)'
            case '6': return 'Complex duty calculation using all measurements and value'
            case '7': return 'Duty calculated as percentage of customs value (ad valorem)'
            default: return 'Standard calculation based on available measurements'
        }
    }

    // Fallback function for when API is unavailable - MINIMAL hardcoding
    const determineQuantityRequirementsFallback = (hts: HtsCodeDetails): QuantityRequirement => {
        // When API fails, show conservative form requiring all possible inputs
        // This ensures users can always input data, even without backend connectivity
        const hasQ1 = !!hts.quantity1Code
        const hasQ2 = !!hts.quantity2Code

        return {
            needsQuantity1: hasQ1, // Show quantity1 field if HTS has a quantity1 code
            needsQuantity2: hasQ2, // Show quantity2 field if HTS has a quantity2 code  
            needsCustomsValue: true, // Always show customs value as fallback
            quantity1Label: `Primary Quantity${hts.quantity1Code ? ` (${hts.quantity1Code})` : ''}`,
            quantity2Label: `Secondary Quantity${hts.quantity2Code ? ` (${hts.quantity2Code})` : ''}`,
            quantity1Unit: hts.quantity1Code || 'units',
            quantity2Unit: hts.quantity2Code || 'units',
            rateTypeInfo: 'Unable to determine rate type - API unavailable. Please check your inputs.'
        }
    }

    const fillTestData = () => {
        // Clear HTS first to reset state
        setValue('htsCode', '')
        setSelectedHts(null)

        // Fill other fields first
        setValue('productName', 'Coffee, not roasted, not decaffeinated')
        setValue('productDescription', 'High quality arabica coffee beans')
        setValue('exportCountry', 'BRA')
        setValue('importCountry', 'USA')
        setValue('customsValue', '25000')

        // Set HTS code after a small delay to trigger animation
        setTimeout(() => {
            setValue('htsCode', '0901110000')
        }, 500)
    }

    // Common styles
    const inputStyle = {
        width: '100%',
        padding: '0.75rem',
        borderRadius: '0.5rem',
        border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
        backgroundColor: isDark ? '#1f2937' : '#ffffff',
        color: isDark ? '#ffffff' : '#1f2937',
        fontSize: '0.875rem',
        transition: 'all 0.3s ease',
        outline: 'none',
        boxSizing: 'border-box' as const
    }

    const selectStyle = {
        ...inputStyle,
        paddingRight: '2.5rem',
        appearance: 'none' as const,
        backgroundImage: `url("data:image/svg+xml;charset=UTF-8,%3csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='${isDark ? '%23ffffff' : '%23374151'}' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3e%3cpolyline points='6,9 12,15 18,9'%3e%3c/polyline%3e%3c/svg%3e")`,
        backgroundRepeat: 'no-repeat',
        backgroundPosition: 'right 0.75rem center',
        backgroundSize: '1rem'
    }

    const labelStyle = {
        color: isDark ? '#e5e7eb' : '#374151',
        fontSize: '0.875rem',
        fontWeight: '500',
        marginBottom: '0.5rem',
        display: 'block'
    }

    const errorStyle = {
        color: '#ef4444',
        fontSize: '0.75rem',
        marginTop: '0.25rem'
    }

    return (
        <div style={{
            backgroundColor: isDark ? '#1f2937' : '#ffffff',
            borderRadius: '0.5rem',
            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
            padding: '1.5rem',
            maxWidth: '100%',
            boxSizing: 'border-box'
        }}>
            {/* Header */}
            <div style={{
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'space-between',
                gap: '0.75rem',
                marginBottom: '1.5rem',
                flexWrap: 'wrap'
            }}>
                <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
                    <div style={{
                        width: '2.5rem',
                        height: '2.5rem',
                        backgroundColor: '#06b6d4',
                        borderRadius: '0.5rem',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        flexShrink: 0
                    }}>
                        <Package style={{ width: '1.25rem', height: '1.25rem', color: '#ffffff' }} />
                    </div>
                    <div>
                        <h2 style={{
                            fontSize: '1.25rem',
                            fontWeight: '600',
                            color: isDark ? '#ffffff' : '#1f2937',
                            margin: 0
                        }}>
                            Tariff Calculator
                        </h2>
                        <p style={{
                            color: isDark ? '#9ca3af' : '#6b7280',
                            fontSize: '0.875rem',
                            margin: 0
                        }}>
                            Smart form adapts based on your product classification
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    onClick={fillTestData}
                    style={{
                        backgroundColor: isDark ? '#374151' : '#f3f4f6',
                        color: isDark ? '#e5e7eb' : '#374151',
                        padding: '0.75rem 1rem',
                        borderRadius: '0.5rem',
                        border: `1px solid ${isDark ? '#4b5563' : '#d1d5db'}`,
                        fontSize: '0.875rem',
                        fontWeight: '500',
                        cursor: 'pointer',
                        transition: 'all 0.3s ease',
                        flexShrink: 0
                    }}
                >
                    Fill Test Data
                </button>
            </div>

            <form onSubmit={handleSubmit(handleFormSubmit)}>
                {/* Core Fields Section */}
                <div style={{
                    backgroundColor: isDark ? '#111827' : '#f9fafb',
                    borderRadius: '0.5rem',
                    padding: '1.5rem',
                    marginBottom: '1.5rem',
                    border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`
                }}>
                    <h3 style={{
                        fontSize: '1rem',
                        fontWeight: '600',
                        color: isDark ? '#ffffff' : '#1f2937',
                        margin: '0 0 1rem 0',
                        display: 'flex',
                        alignItems: 'center',
                        gap: '0.5rem'
                    }}>
                        <MapPin style={{ width: '1rem', height: '1rem', color: '#06b6d4' }} />
                        Trade Route & Product
                    </h3>

                    {/* Countries Row */}
                    <div style={{
                        display: 'grid',
                        gridTemplateColumns: '1fr 1fr',
                        gap: '1rem',
                        marginBottom: '1.5rem'
                    }}>
                        <div>
                            <label style={labelStyle}>Export Country (From) *</label>
                            <select
                                {...register('exportCountry')}
                                style={{
                                    ...selectStyle,
                                    borderColor: errors.exportCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                                }}
                            >
                                <option value="">Select origin...</option>
                                {countries.map(country => (
                                    <option key={country.value} value={country.value}>
                                        {country.label}
                                    </option>
                                ))}
                            </select>
                            {errors.exportCountry && <p style={errorStyle}>{errors.exportCountry.message}</p>}
                        </div>

                        <div>
                            <label style={labelStyle}>Import Country (To) *</label>
                            <select
                                {...register('importCountry')}
                                style={{
                                    ...selectStyle,
                                    borderColor: errors.importCountry ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                                }}
                            >
                                <option value="">Select destination...</option>
                                {countries.map(country => (
                                    <option key={country.value} value={country.value}>
                                        {country.label}
                                    </option>
                                ))}
                            </select>
                            {errors.importCountry && <p style={errorStyle}>{errors.importCountry.message}</p>}
                        </div>
                    </div>

                    {/* Product Name (Optional) */}
                    <div style={{ marginBottom: '1.5rem' }}>
                        <label style={labelStyle}>Product Name (Optional - helps with HTS suggestions)</label>
                        <input
                            {...register('productName')}
                            maxLength={50}
                            style={{
                                ...inputStyle,
                                borderColor: errors.productName ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                            }}
                            placeholder="e.g., Wireless Bluetooth Headphones (max 50 chars)"
                        />
                        <div style={{
                            fontSize: '0.75rem',
                            color: isDark ? '#9ca3af' : '#6b7280',
                            marginTop: '0.25rem'
                        }}>
                            💡 Use 3-5 specific product words for best HTS suggestions (searches after 1 second pause)
                        </div>
                    </div>

                    {/* HTS Code */}
                    <div>
                        <label style={labelStyle}>HTS Code *</label>
                        <HtsAutocomplete
                            value={htsCode}
                            onChange={(value) => setValue('htsCode', value)}
                            productName={watchedValues.productName || ''}
                            productDescription={watchedValues.productDescription || ''}
                            destinationCountry={importCountry}
                            originCountry={watchedValues.exportCountry || ''}
                            placeholder="Enter HTS code or let us suggest based on your product..."
                            error={errors.htsCode?.message}
                        />
                        {errors.htsCode && <p style={errorStyle}>{errors.htsCode.message}</p>}

                        {isLoadingHts && (
                            <div style={{
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem',
                                marginTop: '0.5rem',
                                color: isDark ? '#9ca3af' : '#6b7280',
                                fontSize: '0.75rem'
                            }}>
                                <div style={{
                                    width: '0.875rem',
                                    height: '0.875rem',
                                    border: '2px solid',
                                    borderColor: 'currentColor',
                                    borderTopColor: 'transparent',
                                    borderRadius: '50%',
                                    animation: 'spin 1s linear infinite'
                                }} />
                                Loading product details...
                            </div>
                        )}
                    </div>
                </div>

                {/* Dynamic Quantity Section - Shows only when HTS is selected */}
                {selectedHts && (
                    <div
                        key={selectedHts.htsCode} // Force re-render for animation
                        style={{
                            backgroundColor: isDark ? '#111827' : '#f9fafb',
                            borderRadius: '0.5rem',
                            padding: '1.5rem',
                            marginBottom: '1.5rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                            animation: 'slideDown 0.5s ease-out',
                            transformOrigin: 'top'
                        }}
                    >
                        <h3 style={{
                            fontSize: '1rem',
                            fontWeight: '600',
                            color: isDark ? '#ffffff' : '#1f2937',
                            margin: '0 0 0.5rem 0',
                            display: 'flex',
                            alignItems: 'center',
                            gap: '0.5rem'
                        }}>
                            <Scale style={{ width: '1rem', height: '1rem', color: '#06b6d4' }} />
                            Product Measurements
                        </h3>

                        {/* HTS Info */}
                        <div style={{
                            backgroundColor: isDark ? '#1f2937' : '#ffffff',
                            borderRadius: '0.375rem',
                            padding: '0.75rem',
                            marginBottom: '1rem',
                            border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`
                        }}>
                            <div style={{
                                fontSize: '0.75rem',
                                color: isDark ? '#9ca3af' : '#6b7280',
                                marginBottom: '0.25rem'
                            }}>
                                Selected Classification:
                            </div>
                            <div style={{
                                fontSize: '0.875rem',
                                fontWeight: '600',
                                color: isDark ? '#ffffff' : '#1f2937'
                            }}>
                                {selectedHts.htsCode} - {selectedHts.description}
                            </div>

                            {quantityReqs.rateTypeInfo && (
                                <div style={{
                                    display: 'flex',
                                    alignItems: 'center',
                                    gap: '0.375rem',
                                    marginTop: '0.5rem',
                                    padding: '0.5rem',
                                    backgroundColor: isDark ? '#065f46' : '#ecfdf5',
                                    borderRadius: '0.25rem',
                                    border: `1px solid ${isDark ? '#047857' : '#10b981'}`
                                }}>
                                    <Info style={{ width: '0.875rem', height: '0.875rem', color: '#10b981', flexShrink: 0 }} />
                                    <span style={{
                                        fontSize: '0.75rem',
                                        color: isDark ? '#d1fae5' : '#047857'
                                    }}>
                                        {quantityReqs.rateTypeInfo}
                                    </span>
                                </div>
                            )}
                        </div>

                        {/* Quantity Fields */}
                        {(quantityReqs.needsQuantity1 || quantityReqs.needsQuantity2) ? (
                            <div style={{
                                display: 'grid',
                                gridTemplateColumns: quantityReqs.needsQuantity1 && quantityReqs.needsQuantity2 ? '1fr 1fr' : '1fr',
                                gap: '1rem',
                                marginBottom: '1.5rem'
                            }}>
                                {quantityReqs.needsQuantity1 && (
                                    <div>
                                        <label style={labelStyle}>
                                            {quantityReqs.quantity1Label} *
                                        </label>
                                        <div style={{ position: 'relative' }}>
                                            <Hash style={{
                                                position: 'absolute',
                                                left: '0.75rem',
                                                top: '50%',
                                                transform: 'translateY(-50%)',
                                                width: '1rem',
                                                height: '1rem',
                                                color: isDark ? '#9ca3af' : '#6b7280',
                                                pointerEvents: 'none'
                                            }} />
                                            <input
                                                {...register('quantity')}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                style={{
                                                    ...inputStyle,
                                                    paddingLeft: '2.5rem',
                                                    paddingRight: '3rem',
                                                    borderColor: errors.quantity ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                                                }}
                                                placeholder="0.00"
                                            />
                                            <div style={{
                                                position: 'absolute',
                                                right: '0.75rem',
                                                top: '50%',
                                                transform: 'translateY(-50%)',
                                                fontSize: '0.75rem',
                                                fontWeight: '600',
                                                color: isDark ? '#9ca3af' : '#6b7280',
                                                backgroundColor: isDark ? '#374151' : '#f3f4f6',
                                                padding: '0.25rem 0.5rem',
                                                borderRadius: '0.25rem'
                                            }}>
                                                {quantityReqs.quantity1Unit}
                                            </div>
                                        </div>
                                        {errors.quantity && <p style={errorStyle}>{errors.quantity.message}</p>}
                                    </div>
                                )}

                                {quantityReqs.needsQuantity2 && (
                                    <div>
                                        <label style={labelStyle}>
                                            {quantityReqs.quantity2Label} *
                                        </label>
                                        <div style={{ position: 'relative' }}>
                                            <Hash style={{
                                                position: 'absolute',
                                                left: '0.75rem',
                                                top: '50%',
                                                transform: 'translateY(-50%)',
                                                width: '1rem',
                                                height: '1rem',
                                                color: isDark ? '#9ca3af' : '#6b7280',
                                                pointerEvents: 'none'
                                            }} />
                                            <input
                                                {...register('quantity2')}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                style={{
                                                    ...inputStyle,
                                                    paddingLeft: '2.5rem',
                                                    paddingRight: '3rem',
                                                    borderColor: errors.quantity2 ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                                                }}
                                                placeholder="0.00"
                                            />
                                            <div style={{
                                                position: 'absolute',
                                                right: '0.75rem',
                                                top: '50%',
                                                transform: 'translateY(-50%)',
                                                fontSize: '0.75rem',
                                                fontWeight: '600',
                                                color: isDark ? '#9ca3af' : '#6b7280',
                                                backgroundColor: isDark ? '#374151' : '#f3f4f6',
                                                padding: '0.25rem 0.5rem',
                                                borderRadius: '0.25rem'
                                            }}>
                                                {quantityReqs.quantity2Unit}
                                            </div>
                                        </div>
                                        {errors.quantity2 && <p style={errorStyle}>{errors.quantity2.message}</p>}
                                    </div>
                                )}
                            </div>
                        ) : (
                            <div style={{
                                display: 'flex',
                                alignItems: 'center',
                                gap: '0.5rem',
                                padding: '1rem',
                                backgroundColor: isDark ? '#1f2937' : '#ffffff',
                                borderRadius: '0.375rem',
                                border: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
                                marginBottom: '1.5rem'
                            }}>
                                <CheckCircle style={{ width: '1.25rem', height: '1.25rem', color: '#10b981' }} />
                                <span style={{
                                    fontSize: '0.875rem',
                                    color: isDark ? '#d1d5db' : '#4b5563'
                                }}>
                                    No additional measurements needed for this product - duty calculated as percentage of value
                                </span>
                            </div>
                        )}

                        {/* Customs Value - Now in dynamic section */}
                        {quantityReqs.needsCustomsValue && (
                            <div style={{ marginBottom: '1rem' }}>
                                <label style={labelStyle}>
                                    Customs Value (USD) *
                                    <span style={{
                                        fontSize: '0.75rem',
                                        fontWeight: '400',
                                        color: isDark ? '#9ca3af' : '#6b7280',
                                        marginLeft: '0.5rem'
                                    }}>
                                        - Transaction value for duty & MPF calculation
                                    </span>
                                </label>
                                <div style={{ position: 'relative' }}>
                                    <DollarSign style={{
                                        position: 'absolute',
                                        left: '0.75rem',
                                        top: '50%',
                                        transform: 'translateY(-50%)',
                                        width: '1rem',
                                        height: '1rem',
                                        color: isDark ? '#9ca3af' : '#6b7280',
                                        pointerEvents: 'none'
                                    }} />
                                    <input
                                        {...register('customsValue')}
                                        type="number"
                                        step="0.01"
                                        min="0"
                                        style={{
                                            ...inputStyle,
                                            paddingLeft: '2.5rem',
                                            borderColor: errors.customsValue ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')
                                        }}
                                        placeholder="e.g., 25000.00"
                                    />
                                </div>
                                {errors.customsValue && <p style={errorStyle}>{errors.customsValue.message}</p>}

                                {/* Helper text */}
                                <div style={{
                                    fontSize: '0.75rem',
                                    color: isDark ? '#9ca3af' : '#6b7280',
                                    marginTop: '0.5rem',
                                    display: 'flex',
                                    alignItems: 'center',
                                    gap: '0.375rem'
                                }}>
                                    <Info style={{ width: '0.75rem', height: '0.75rem', flexShrink: 0 }} />
                                    Include the price paid plus shipping/insurance costs to the border
                                </div>
                            </div>
                        )}
                    </div>
                )}

                {/* Submit Button */}
                <button
                    type="submit"
                    disabled={isSubmitting || !selectedHts}
                    style={{
                        backgroundColor: isSubmitting || !selectedHts ? '#6b7280' : '#06b6d4',
                        color: '#ffffff',
                        padding: '0.875rem 1.5rem',
                        borderRadius: '0.5rem',
                        border: 'none',
                        fontSize: '0.875rem',
                        fontWeight: '600',
                        cursor: isSubmitting || !selectedHts ? 'not-allowed' : 'pointer',
                        transition: 'all 0.3s ease',
                        width: '100%',
                        boxSizing: 'border-box',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        gap: '0.5rem'
                    }}
                >
                    {isSubmitting ? (
                        <>
                            <div style={{
                                width: '1rem',
                                height: '1rem',
                                border: '2px solid',
                                borderColor: 'currentColor',
                                borderTopColor: 'transparent',
                                borderRadius: '50%',
                                animation: 'spin 1s linear infinite'
                            }} />
                            Calculating Tariff...
                        </>
                    ) : !selectedHts ? (
                        <>
                            <AlertCircle style={{ width: '1rem', height: '1rem' }} />
                            Select HTS Code to Continue
                        </>
                    ) : (
                        <>
                            <ArrowRight style={{ width: '1rem', height: '1rem' }} />
                            Continue to Shipping Details
                        </>
                    )}
                </button>
            </form>

            {/* CSS Animations */}
            <style jsx>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
        @keyframes slideDown {
          0% {
            opacity: 0;
            transform: translateY(-20px) scaleY(0.8);
            max-height: 0;
            overflow: hidden;
          }
          50% {
            opacity: 0.5;
            transform: translateY(-10px) scaleY(0.9);
          }
          100% {
            opacity: 1;
            transform: translateY(0) scaleY(1);
            max-height: 1000px;
          }
        }
        
        /* Ensure animation always triggers */
        div[style*="slideDown"] {
          animation-fill-mode: both;
          animation-timing-function: cubic-bezier(0.34, 1.56, 0.64, 1);
        }
      `}</style>
        </div>
    )
}