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
    const inputClasses = `w-full p-3 rounded-lg border text-sm transition-all duration-300 outline-none box-border focus:border-cyan-500 ${
        isDark ? 'bg-gray-800 border-gray-600 text-white' : 'bg-white border-gray-300 text-gray-900'
    }`

    const selectClasses = `w-full p-3 pr-10 rounded-lg border text-sm transition-all duration-300 outline-none box-border appearance-none focus:border-cyan-500 ${
        isDark ? 'bg-gray-800 border-gray-600 text-white' : 'bg-white border-gray-300 text-gray-900'
    }`

    const labelClasses = `block text-sm font-medium mb-2 ${
        isDark ? 'text-gray-200' : 'text-gray-700'
    }`

    const errorClasses = 'text-red-500 text-xs mt-1'

    return (
        <div className={`rounded-lg border p-6 max-w-full box-border ${
            isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
        }`}>
            {/* Header */}
            <div className="flex items-center justify-between gap-3 mb-6 flex-wrap">
                <div className="flex items-center gap-3">
                    <div className="w-10 h-10 bg-cyan-500 rounded-lg flex items-center justify-center flex-shrink-0">
                        <Package className="w-5 h-5 text-white" />
                    </div>
                    <div>
                        <h2 className={`text-xl font-semibold m-0 ${
                            isDark ? 'text-white' : 'text-gray-900'
                        }`}>
                            Tariff Calculator
                        </h2>
                        <p className={`text-sm m-0 ${
                            isDark ? 'text-gray-400' : 'text-gray-500'
                        }`}>
                            Smart form adapts based on your product classification
                        </p>
                    </div>
                </div>

                <button
                    type="button"
                    onClick={fillTestData}
                    className={`px-4 py-3 text-sm font-medium rounded-lg border cursor-pointer transition-all duration-300 flex-shrink-0 hover:opacity-80 ${
                        isDark
                            ? 'bg-gray-600 text-gray-200 border-gray-500'
                            : 'bg-gray-100 text-gray-700 border-gray-300'
                    }`}
                >
                    Fill Test Data
                </button>
            </div>

            <form onSubmit={handleSubmit(handleFormSubmit)}>
                {/* Core Fields Section */}
                <div className={`rounded-lg p-6 mb-6 border ${
                    isDark ? 'bg-gray-900 border-gray-600' : 'bg-gray-50 border-gray-200'
                }`}>
                    <h3 className={`text-base font-semibold mb-4 flex items-center gap-2 ${
                        isDark ? 'text-white' : 'text-gray-900'
                    }`}>
                        <MapPin className="w-4 h-4 text-cyan-500" />
                        Trade Route & Product
                    </h3>

                    {/* Countries Row */}
                    <div className="grid grid-cols-1 md:grid-cols-2 gap-4 mb-6">
                        <div>
                            <label className={labelClasses}>Export Country (From) *</label>
                            <select
                                {...register('exportCountry')}
                                className={`${selectClasses} ${
                                    errors.exportCountry ? 'border-red-500' : ''
                                }`}
                            >
                                <option value="">Select origin...</option>
                                {countries.map(country => (
                                    <option key={country.value} value={country.value}>
                                        {country.label}
                                    </option>
                                ))}
                            </select>
                            {errors.exportCountry && <p className={errorClasses}>{errors.exportCountry.message}</p>}
                        </div>

                        <div>
                            <label className={labelClasses}>Import Country (To) *</label>
                            <select
                                {...register('importCountry')}
                                className={`${selectClasses} ${
                                    errors.importCountry ? 'border-red-500' : ''
                                }`}
                            >
                                <option value="">Select destination...</option>
                                {countries.map(country => (
                                    <option key={country.value} value={country.value}>
                                        {country.label}
                                    </option>
                                ))}
                            </select>
                            {errors.importCountry && <p className={errorClasses}>{errors.importCountry.message}</p>}
                        </div>
                    </div>

                    {/* Product Name (Optional) */}
                    <div className="mb-6">
                        <label className={labelClasses}>Product Name (Optional - helps with HTS suggestions)</label>
                        <input
                            {...register('productName')}
                            maxLength={50}
                            className={`${inputClasses} ${
                                errors.productName ? 'border-red-500' : ''
                            }`}
                            placeholder="e.g., Wireless Bluetooth Headphones (max 50 chars)"
                        />
                        <div className={`text-xs mt-1 ${
                            isDark ? 'text-gray-400' : 'text-gray-500'
                        }`}>
                            💡 Use 3-5 specific product words for best HTS suggestions (searches after 1 second pause)
                        </div>
                    </div>

                    {/* HTS Code */}
                    <div>
                        <label className={labelClasses}>HTS Code *</label>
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
                        {errors.htsCode && <p className={errorClasses}>{errors.htsCode.message}</p>}

                        {isLoadingHts && (
                            <div className={`flex items-center gap-2 mt-2 text-xs ${
                                isDark ? 'text-gray-400' : 'text-gray-500'
                            }`}>
                                <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                Loading product details...
                            </div>
                        )}
                    </div>
                </div>

                {/* Dynamic Quantity Section - Shows only when HTS is selected */}
                {selectedHts && (
                    <div
                        key={selectedHts.htsCode} // Force re-render for animation
                        className={`rounded-lg p-6 mb-6 border animate-[slideDown_0.5s_ease-out] origin-top ${
                            isDark ? 'bg-gray-900 border-gray-600' : 'bg-gray-50 border-gray-200'
                        }`}
                    >
                        <h3 className={`text-base font-semibold mb-2 flex items-center gap-2 ${
                            isDark ? 'text-white' : 'text-gray-900'
                        }`}>
                            <Scale className="w-4 h-4 text-cyan-500" />
                            Product Measurements
                        </h3>

                        {/* HTS Info */}
                        <div className={`rounded-md p-3 mb-4 border ${
                            isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
                        }`}>
                            <div className={`text-xs mb-1 ${
                                isDark ? 'text-gray-400' : 'text-gray-500'
                            }`}>
                                Selected Classification:
                            </div>
                            <div className={`text-sm font-semibold ${
                                isDark ? 'text-white' : 'text-gray-900'
                            }`}>
                                {selectedHts.htsCode} - {selectedHts.description}
                            </div>

                            {quantityReqs.rateTypeInfo && (
                                <div className={`flex items-center gap-1.5 mt-2 p-2 rounded border ${
                                    isDark ? 'bg-emerald-900 border-emerald-700' : 'bg-emerald-50 border-emerald-400'
                                }`}>
                                    <Info className="w-3.5 h-3.5 text-emerald-500 flex-shrink-0" />
                                    <span className={`text-xs ${
                                        isDark ? 'text-emerald-200' : 'text-emerald-700'
                                    }`}>
                                        {quantityReqs.rateTypeInfo}
                                    </span>
                                </div>
                            )}
                        </div>

                        {/* Quantity Fields */}
                        {(quantityReqs.needsQuantity1 || quantityReqs.needsQuantity2) ? (
                            <div className={`grid gap-4 mb-6 ${
                                quantityReqs.needsQuantity1 && quantityReqs.needsQuantity2 ? 'grid-cols-1 md:grid-cols-2' : 'grid-cols-1'
                            }`}>
                                {quantityReqs.needsQuantity1 && (
                                    <div>
                                        <label className={labelClasses}>
                                            {quantityReqs.quantity1Label} *
                                        </label>
                                        <div className="relative">
                                            <Hash className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                                                isDark ? 'text-gray-400' : 'text-gray-500'
                                            }`} />
                                            <input
                                                {...register('quantity')}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                className={`${inputClasses} pl-10 pr-12 ${
                                                    errors.quantity ? 'border-red-500' : ''
                                                }`}
                                                placeholder="0.00"
                                            />
                                            <div className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
                                                isDark ? 'text-gray-400 bg-gray-600' : 'text-gray-500 bg-gray-100'
                                            }`}>
                                                {quantityReqs.quantity1Unit}
                                            </div>
                                        </div>
                                        {errors.quantity && <p className={errorClasses}>{errors.quantity.message}</p>}
                                    </div>
                                )}

                                {quantityReqs.needsQuantity2 && (
                                    <div>
                                        <label className={labelClasses}>
                                            {quantityReqs.quantity2Label} *
                                        </label>
                                        <div className="relative">
                                            <Hash className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                                                isDark ? 'text-gray-400' : 'text-gray-500'
                                            }`} />
                                            <input
                                                {...register('quantity2')}
                                                type="number"
                                                step="0.01"
                                                min="0"
                                                className={`${inputClasses} pl-10 pr-12 ${
                                                    errors.quantity2 ? 'border-red-500' : ''
                                                }`}
                                                placeholder="0.00"
                                            />
                                            <div className={`absolute right-3 top-1/2 transform -translate-y-1/2 text-xs font-semibold px-2 py-1 rounded ${
                                                isDark ? 'text-gray-400 bg-gray-600' : 'text-gray-500 bg-gray-100'
                                            }`}>
                                                {quantityReqs.quantity2Unit}
                                            </div>
                                        </div>
                                        {errors.quantity2 && <p className={errorClasses}>{errors.quantity2.message}</p>}
                                    </div>
                                )}
                            </div>
                        ) : (
                            <div className={`flex items-center gap-2 p-4 rounded-md border mb-6 ${
                                isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
                            }`}>
                                <CheckCircle className="w-5 h-5 text-emerald-500" />
                                <span className={`text-sm ${
                                    isDark ? 'text-gray-300' : 'text-gray-600'
                                }`}>
                                    No additional measurements needed for this product - duty calculated as percentage of value
                                </span>
                            </div>
                        )}

                        {/* Customs Value - Now in dynamic section */}
                        {quantityReqs.needsCustomsValue && (
                            <div className="mb-4">
                                <label className={labelClasses}>
                                    Customs Value (USD) *
                                    <span className={`text-xs font-normal ml-2 ${
                                        isDark ? 'text-gray-400' : 'text-gray-500'
                                    }`}>
                                        - Transaction value for duty & MPF calculation
                                    </span>
                                </label>
                                <div className="relative">
                                    <DollarSign className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${
                                        isDark ? 'text-gray-400' : 'text-gray-500'
                                    }`} />
                                    <input
                                        {...register('customsValue')}
                                        type="number"
                                        step="0.01"
                                        min="0"
                                        className={`${inputClasses} pl-10 ${
                                            errors.customsValue ? 'border-red-500' : ''
                                        }`}
                                        placeholder="e.g., 25000.00"
                                    />
                                </div>
                                {errors.customsValue && <p className={errorClasses}>{errors.customsValue.message}</p>}

                                {/* Helper text */}
                                <div className={`text-xs mt-2 flex items-center gap-1.5 ${
                                    isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>
                                    <Info className="w-3 h-3 flex-shrink-0" />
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
                    className={`w-full py-3.5 px-6 rounded-lg border-none text-sm font-semibold text-white transition-all duration-300 box-border flex items-center justify-center gap-2 ${
                        isSubmitting || !selectedHts
                            ? 'bg-gray-500 cursor-not-allowed'
                            : 'bg-cyan-500 cursor-pointer hover:bg-cyan-600'
                    }`}
                >
                    {isSubmitting ? (
                        <>
                            <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
                            Calculating Tariff...
                        </>
                    ) : !selectedHts ? (
                        <>
                            <AlertCircle className="w-4 h-4" />
                            Select HTS Code to Continue
                        </>
                    ) : (
                        <>
                            <ArrowRight className="w-4 h-4" />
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