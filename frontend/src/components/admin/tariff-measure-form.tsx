'use client'

import React, { useState, useEffect, useMemo } from 'react'
import { useTheme } from 'next-themes'
import { TariffMeasure, CreateTariffMeasureRequest, UpdateTariffMeasureRequest } from '@/lib/api-client'
import { useCreateTariffMeasureMutation, useUpdateTariffMeasureMutation, useCountriesQuery, useHtsCodeLookupQuery, useAgreementsBetweenCountriesQuery } from '@/lib/api-hooks'
import { CountrySelect } from '@/components/ui/country-select'
import { RateTypeSelect } from '@/components/ui/rate-type-select'
import { HtsAutocomplete } from '@/features/tariff-calculator/components/hts-autocomplete'
import { X, MapPin, Hash, DollarSign, Calendar, CheckCircle, AlertCircle, Info } from 'lucide-react'

interface TariffMeasureFormProps {
    measure?: TariffMeasure
    isOpen: boolean
    onClose: () => void
    onSave: () => void
}

// Rate requirements for dynamic field display
interface RateRequirement {
    needsAdValRate: boolean
    needsSpecificRate: boolean
    needsOtherRate: boolean
    rateTypeCode: string
    rateTypeDescription: string
}

const DEFAULT_RATE_REQUIREMENTS: RateRequirement = {
    needsAdValRate: true,
    needsSpecificRate: true,
    needsOtherRate: true,
    rateTypeCode: '',
    rateTypeDescription: 'Please select countries and HTS code to determine rate requirements'
}

export function TariffMeasureForm({ measure, isOpen, onClose, onSave }: TariffMeasureFormProps) {
    const [formData, setFormData] = useState({
        htsCode: '',
        importCountry: '',
        exportCountry: '',
        agreementId: '',
        rateTypeCode: '',
        adValRate: '',
        specificRate: '',
        otherRate: '',
        effectiveFrom: new Date().toISOString().split('T')[0],
    })

    const [rateReqs, setRateReqs] = useState<RateRequirement>({
        ...DEFAULT_RATE_REQUIREMENTS,
    })

    // Theme support
    const { resolvedTheme } = useTheme()
    const isDark = resolvedTheme === 'dark'

    // React Query hooks for data fetching
    const { data: countries, isLoading: countriesLoading } = useCountriesQuery()

    // Dynamic agreement lookup based on selected countries
    const { data: availableAgreements, isLoading: agreementsLoading } = useAgreementsBetweenCountriesQuery(
        formData.importCountry,
        formData.exportCountry,
        {
            enabled: Boolean(formData.importCountry && formData.exportCountry)
        }
    )

    // HTS code lookup to get database ID
    const { data: htsCodeData, isLoading: htsLoading, error: htsError } = useHtsCodeLookupQuery(
        formData.htsCode,
        formData.importCountry,
        {
            enabled: Boolean(formData.htsCode && formData.importCountry && formData.htsCode.length >= 6)
        }
    )

    // We don't need HTS details - user selects rate type manually

    // Helper function to get rate type description and field requirements
    const determineRateRequirements = React.useCallback((rateTypeCode: string): RateRequirement => {
        const cleanCode = rateTypeCode.replace(/\.0+$/, '')

        // Handle numeric rate type codes (0-7) from your database
        switch (cleanCode) {
            case '0':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: false,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Duty-free product - no duty charged'
                }
            case '1':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Duty calculated based on weight'
                }
            case '2':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Duty calculated based on quantity'
                }
            case '3':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Duty calculated on both measurements'
                }
            case '4':
                return {
                    needsAdValRate: true,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Compound rate - both weight/quantity and value'
                }
            case '5':
                return {
                    needsAdValRate: true,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Compound rate - both quantity and value'
                }
            case '6':
                return {
                    needsAdValRate: true,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Complex duty - all measurements and value'
                }
            case '7':
                return {
                    needsAdValRate: true,
                    needsSpecificRate: false,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Ad Valorem - percentage of customs value'
                }
            // Handle letter-based codes
            case 'AD':
            case 'ADVAL':
                return {
                    needsAdValRate: true,
                    needsSpecificRate: false,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Ad Valorem - percentage of customs value'
                }
            case 'SP':
            case 'SPECIFIC':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: true,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Specific - fixed amount per unit'
                }
            case 'FR':
            case 'FREE':
                return {
                    needsAdValRate: false,
                    needsSpecificRate: false,
                    needsOtherRate: false,
                    rateTypeCode,
                    rateTypeDescription: 'Free - duty-free product'
                }
            default:
                return {
                    needsAdValRate: false,
                    needsSpecificRate: false,
                    needsOtherRate: true,
                    rateTypeCode,
                    rateTypeDescription: 'Other rate type - please specify details'
                }
        }
    }, [])

    // Reset rate requirements when form is cleared
    React.useEffect(() => {
        if (!formData.rateTypeCode) {
            setRateReqs({ ...DEFAULT_RATE_REQUIREMENTS })
        }
    }, [formData.rateTypeCode])

    // Update rate requirements when user manually selects a rate type
    React.useEffect(() => {
        if (formData.rateTypeCode) {
            const requirements = determineRateRequirements(formData.rateTypeCode)
            setRateReqs(requirements)
        }
    }, [formData.rateTypeCode, determineRateRequirements])

    // Mutation hooks
    const createMutation = useCreateTariffMeasureMutation({
        onSuccess: () => {
            onSave()
            onClose()
        },
        onError: (error) => {
            console.error('Failed to create tariff measure:', error)
            alert('Failed to create tariff measure')
        }
    })

    const updateMutation = useUpdateTariffMeasureMutation({
        onSuccess: () => {
            onSave()
            onClose()
        },
        onError: (error) => {
            console.error('Failed to update tariff measure:', error)
            alert('Failed to update tariff measure')
        }
    })

    // Load data when component mounts or measure changes
    useEffect(() => {
        if (isOpen) {
            if (measure) {
                setFormData({
                    htsCode: measure.htsCode?.htsCode || '',
                    importCountry: measure.agreement?.importCountry?.iso3 || '',
                    exportCountry: measure.agreement?.exportCountry?.iso3 || '',
                    agreementId: measure.agreement?.id?.toString() || '',
                    rateTypeCode: measure.rateTypeCode || '',
                    adValRate: measure.adValRate?.toString() || '',
                    specificRate: measure.specificRate?.toString() || '',
                    otherRate: measure.otherRate?.toString() || '',
                    effectiveFrom: measure.effectiveFrom ? new Date(measure.effectiveFrom).toISOString().split('T')[0] : new Date().toISOString().split('T')[0],
                })
            } else {
                setFormData({
                    htsCode: '',
                    importCountry: '',
                    exportCountry: '',
                    agreementId: '',
                    rateTypeCode: '',
                    adValRate: '',
                    specificRate: '',
                    otherRate: '',
                    effectiveFrom: new Date().toISOString().split('T')[0],
                })
            }
        }
    }, [isOpen, measure])

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()

        // Validate that we have the HTS code ID from lookup
        if (!htsCodeData?.id) {
            alert('Please enter a valid HTS code and wait for it to be looked up')
            return
        }

        // Prepare the data in the format the backend expects (full TariffMeasure entity)
        const submitData = {
            htsCode: { id: htsCodeData.id },
            agreement: { id: parseInt(formData.agreementId) },
            rateTypeCode: formData.rateTypeCode,
            adValRate: formData.adValRate ? parseFloat(formData.adValRate) : null,
            specificRate: formData.specificRate ? parseFloat(formData.specificRate) : null,
            otherRate: formData.otherRate ? parseFloat(formData.otherRate) : null,
            effectiveFrom: new Date(formData.effectiveFrom).toISOString(),
        }

        if (measure?.id) {
            // Update existing measure
            updateMutation.mutate({
                id: measure.id,
                data: { ...submitData, id: measure.id }
            })
        } else {
            // Create new measure
            createMutation.mutate(submitData)
        }
    }

    const handleInputChange = (field: string, value: string) => {
        setFormData(prev => ({
            ...prev,
            [field]: value
        }))

        // Clear dependent fields when countries change
        if (field === 'importCountry' || field === 'exportCountry') {
            setFormData(prev => ({
                ...prev,
                agreementId: '',
                [field]: value
            }))
        }
        if (field === 'importCountry') {
            setFormData(prev => ({
                ...prev,
                htsCode: '',
                [field]: value
            }))
        }
    }

    if (!isOpen) return null

    const canSubmit = htsCodeData?.id && formData.agreementId && rateReqs.rateTypeCode && !createMutation.isPending && !updateMutation.isPending

    return (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div className={`rounded-lg p-6 max-w-4xl w-full mx-4 max-h-screen overflow-y-auto ${isDark ? 'bg-gray-800' : 'bg-white'}`}>
                <div className="flex items-center justify-between mb-6">
                    <h2 className={`text-xl font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>
                        {measure?.id ? 'Edit' : 'Add'} Tariff Measure
                    </h2>
                    <button
                        onClick={onClose}
                        className={`transition-colors ${isDark ? 'text-gray-400 hover:text-gray-300' : 'text-gray-400 hover:text-gray-600'}`}
                    >
                        <X className="h-6 w-6" />
                    </button>
                </div>

                {countriesLoading ? (
                    <div className="flex justify-center py-8">
                        <div className="text-gray-500">Loading form data...</div>
                    </div>
                ) : (
                    <form onSubmit={handleSubmit} className="space-y-6">
                        {/* Countries Section */}
                        <div className={`rounded-lg p-6 border ${isDark ? 'bg-gray-900 border-gray-600' : 'bg-gray-50 border-gray-200'}`}>
                            <h3 className={`text-base font-semibold mb-4 flex items-center gap-2 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                <MapPin className="w-4 h-4 text-cyan-500" />
                                Trade Route
                            </h3>

                            <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                                <CountrySelect
                                    value={formData.exportCountry}
                                    onChange={(value) => handleInputChange('exportCountry', value)}
                                    label="Export Country (From) *"
                                    placeholder="Select origin..."
                                    countries="all"
                                />

                                <CountrySelect
                                    value={formData.importCountry}
                                    onChange={(value) => handleInputChange('importCountry', value)}
                                    label="Import Country (To) *"
                                    placeholder="Select destination..."
                                    countries="import-only"
                                />
                            </div>
                        </div>

                        {/* Agreement Selection */}
                        {formData.importCountry && formData.exportCountry && (
                            <div>
                                <label htmlFor="agreementId" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                    Agreement *
                                </label>
                                {agreementsLoading ? (
                                    <div className={`flex items-center gap-2 text-xs ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                        <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                        Loading agreements...
                                    </div>
                                ) : (
                                    <select
                                        id="agreementId"
                                        value={formData.agreementId}
                                        onChange={(e) => handleInputChange('agreementId', e.target.value)}
                                        required
                                        className={`mt-1 block w-full px-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                                            isDark
                                                ? 'bg-gray-700 border-gray-600 text-white'
                                                : 'bg-white border-gray-300 text-gray-900'
                                        }`}
                                    >
                                        <option value="">Select Agreement</option>
                                        {availableAgreements?.map((agreement) => (
                                            <option key={agreement.id} value={agreement.id}>
                                                {agreement.agreement} ({agreement.exportCountry.iso3} → {agreement.importCountry.iso3})
                                            </option>
                                        ))}
                                    </select>
                                )}

                                {availableAgreements && availableAgreements.length === 0 && !agreementsLoading && (
                                    <div className="mt-1 text-sm text-amber-500">
                                        No agreements found between {formData.exportCountry} and {formData.importCountry}
                                    </div>
                                )}
                            </div>
                        )}

                        {/* HTS Code Section */}
                        <div>
                            <label htmlFor="htsCode" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                HTS Code *
                                {!formData.importCountry && (
                                    <span className="text-xs font-normal ml-2 text-amber-500">
                                        - Select import country first
                                    </span>
                                )}
                            </label>
                            <HtsAutocomplete
                                value={formData.htsCode}
                                onChange={(value) => handleInputChange('htsCode', value)}
                                productName=""
                                productDescription=""
                                destinationCountry={formData.importCountry}
                                placeholder={
                                    !formData.importCountry
                                        ? "Select import country first..."
                                        : "Enter HTS code (e.g., 1012100)..."
                                }
                                disabled={!formData.importCountry}
                            />

                            {htsLoading && (
                                <div className={`flex items-center gap-2 mt-2 text-xs ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                    <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                    Looking up HTS code...
                                </div>
                            )}

                            {htsError && (
                                <div className={`mt-2 p-3 rounded border ${isDark ? 'bg-red-900 border-red-700' : 'bg-red-50 border-red-400'}`}>
                                    <div className="flex items-center gap-2">
                                        <AlertCircle className="w-4 h-4 text-red-500" />
                                        <div className={`text-xs font-medium ${isDark ? 'text-red-200' : 'text-red-700'}`}>
                                            HTS Code Not Found
                                        </div>
                                    </div>
                                    <div className={`text-sm mt-1 ${isDark ? 'text-red-100' : 'text-red-800'}`}>
                                        No HTS code "{formData.htsCode}" found for {formData.importCountry}. Please check the code and try again.
                                    </div>
                                </div>
                            )}

                            {htsCodeData && (
                                <div className={`mt-2 p-3 rounded border ${isDark ? 'bg-emerald-900 border-emerald-700' : 'bg-emerald-50 border-emerald-400'}`}>
                                    <div className="flex items-center gap-2">
                                        <CheckCircle className="w-4 h-4 text-emerald-500" />
                                        <div className={`text-xs font-medium ${isDark ? 'text-emerald-200' : 'text-emerald-700'}`}>
                                            HTS Code Found
                                        </div>
                                    </div>
                                    <div className={`text-sm mt-1 ${isDark ? 'text-emerald-100' : 'text-emerald-800'}`}>
                                        {htsCodeData.htsCode} - {htsCodeData.briefDescription}
                                    </div>
                                </div>
                            )}
                        </div>

                        {/* Rate Type Code Selection */}
                        <RateTypeSelect
                            value={formData.rateTypeCode}
                            onChange={(value) => handleInputChange('rateTypeCode', value)}
                            label="Rate Type Code *"
                            placeholder="Select rate type..."
                            required
                        />

                        {/* Rate Type Information Display */}
                        {rateReqs.rateTypeCode && (
                            <div className={`p-4 rounded-md border ${isDark ? 'bg-cyan-900 border-cyan-700' : 'bg-cyan-50 border-cyan-400'}`}>
                                <div className="flex items-center gap-2">
                                    <Info className="w-4 h-4 text-cyan-500" />
                                    <div className={`text-xs font-medium ${isDark ? 'text-cyan-200' : 'text-cyan-700'}`}>
                                        Rate Type: {rateReqs.rateTypeCode.replace(/\.0+$/, '')}
                                    </div>
                                </div>
                                <div className={`text-sm mt-1 ${isDark ? 'text-cyan-100' : 'text-cyan-800'}`}>
                                    {rateReqs.rateTypeDescription}
                                </div>
                            </div>
                        )}

                        {/* Dynamic Rate Fields */}
                        {rateReqs.rateTypeCode && (rateReqs.needsAdValRate || rateReqs.needsSpecificRate || rateReqs.needsOtherRate) && (
                            <div className={`rounded-lg p-6 border ${isDark ? 'bg-gray-900 border-gray-600' : 'bg-gray-50 border-gray-200'}`}>
                                <h3 className={`text-base font-semibold mb-4 flex items-center gap-2 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                    <Hash className="w-4 h-4 text-cyan-500" />
                                    Rate Details
                                </h3>

                                <div className={`grid gap-4 ${
                                    [rateReqs.needsAdValRate, rateReqs.needsSpecificRate, rateReqs.needsOtherRate].filter(Boolean).length === 1
                                        ? 'grid-cols-1 max-w-md'
                                        : [rateReqs.needsAdValRate, rateReqs.needsSpecificRate, rateReqs.needsOtherRate].filter(Boolean).length === 2
                                            ? 'grid-cols-1 md:grid-cols-2'
                                            : 'grid-cols-1 md:grid-cols-3'
                                }`}>
                                    {rateReqs.needsAdValRate && (
                                        <div>
                                            <label htmlFor="adValRate" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                                Ad Valorem Rate (%) *
                                            </label>
                                            <div className="relative">
                                                <Hash className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                                                <input
                                                    type="number"
                                                    id="adValRate"
                                                    step="0.0001"
                                                    min="0"
                                                    max="100"
                                                    value={formData.adValRate}
                                                    onChange={(e) => handleInputChange('adValRate', e.target.value)}
                                                    required
                                                    className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                                                        isDark
                                                            ? 'bg-gray-700 border-gray-600 text-white'
                                                            : 'bg-white border-gray-300 text-gray-900'
                                                    }`}
                                                    placeholder="0.0000"
                                                />
                                            </div>
                                            <div className={`text-xs mt-1 ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                Percentage of customs value
                                            </div>
                                        </div>
                                    )}

                                    {rateReqs.needsSpecificRate && (
                                        <div>
                                            <label htmlFor="specificRate" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                                Specific Rate (USD) *
                                            </label>
                                            <div className="relative">
                                                <DollarSign className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                                                <input
                                                    type="number"
                                                    id="specificRate"
                                                    step="0.0001"
                                                    min="0"
                                                    value={formData.specificRate}
                                                    onChange={(e) => handleInputChange('specificRate', e.target.value)}
                                                    required
                                                    className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                                                        isDark
                                                            ? 'bg-gray-700 border-gray-600 text-white'
                                                            : 'bg-white border-gray-300 text-gray-900'
                                                    }`}
                                                    placeholder="0.0000"
                                                />
                                            </div>
                                            <div className={`text-xs mt-1 ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                Fixed amount per unit
                                            </div>
                                        </div>
                                    )}

                                    {rateReqs.needsOtherRate && (
                                        <div>
                                            <label htmlFor="otherRate" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                                Other Rate Details *
                                            </label>
                                            <input
                                                type="text"
                                                id="otherRate"
                                                value={formData.otherRate}
                                                onChange={(e) => handleInputChange('otherRate', e.target.value)}
                                                required
                                                className={`block w-full px-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                                                    isDark
                                                        ? 'bg-gray-700 border-gray-600 text-white'
                                                        : 'bg-white border-gray-300 text-gray-900'
                                                }`}
                                                placeholder="Specify rate details"
                                            />
                                            <div className={`text-xs mt-1 ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                Rate description or formula
                                            </div>
                                        </div>
                                    )}
                                </div>

                                {/* Helper text for compound/mixed rates */}
                                {(rateReqs.needsAdValRate && rateReqs.needsSpecificRate) && (
                                    <div className={`mt-4 p-3 rounded border ${isDark ? 'bg-blue-900 border-blue-700' : 'bg-blue-50 border-blue-400'}`}>
                                        <div className={`text-xs ${isDark ? 'text-blue-200' : 'text-blue-700'}`}>
                                            <strong>
                                                {rateReqs.rateTypeCode.toUpperCase().includes('CP') || rateReqs.rateTypeCode.toUpperCase().includes('COMPOUND')
                                                    ? 'Compound Rate:'
                                                    : 'Mixed Rate:'}
                                            </strong>
                                            {rateReqs.rateTypeCode.toUpperCase().includes('CP') || rateReqs.rateTypeCode.toUpperCase().includes('COMPOUND')
                                                ? ' Both ad valorem and specific rates will be applied (added together)'
                                                : ' The higher of the ad valorem or specific rate will be applied'}
                                        </div>
                                    </div>
                                )}
                            </div>
                        )}

                        {/* Show message when no rate fields are needed (e.g., duty-free) */}
                        {rateReqs.rateTypeCode && !rateReqs.needsAdValRate && !rateReqs.needsSpecificRate && !rateReqs.needsOtherRate && (
                            <div className={`p-4 rounded-md border ${isDark ? 'bg-emerald-900 border-emerald-700' : 'bg-emerald-50 border-emerald-400'}`}>
                                <div className="flex items-center gap-2">
                                    <CheckCircle className="w-4 h-4 text-emerald-500" />
                                    <div className={`text-sm ${isDark ? 'text-emerald-100' : 'text-emerald-800'}`}>
                                        {rateReqs.rateTypeDescription} - No additional rate details required.
                                    </div>
                                </div>
                            </div>
                        )}

                        {/* Effective From Date */}
                        <div>
                            <label htmlFor="effectiveFrom" className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                Effective From Date *
                            </label>
                            <div className="relative">
                                <Calendar className={`absolute left-3 top-1/2 transform -translate-y-1/2 w-4 h-4 pointer-events-none ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                                <input
                                    type="date"
                                    id="effectiveFrom"
                                    value={formData.effectiveFrom}
                                    onChange={(e) => handleInputChange('effectiveFrom', e.target.value)}
                                    required
                                    className={`block w-full pl-10 pr-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${
                                        isDark
                                            ? 'bg-gray-700 border-gray-600 text-white'
                                            : 'bg-white border-gray-300 text-gray-900'
                                    }`}
                                />
                            </div>
                        </div>

                        {/* Form Actions */}
                        <div className="flex justify-end gap-3 pt-6">
                            <button
                                type="button"
                                onClick={onClose}
                                className={`px-4 py-2 text-sm font-medium border rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors ${
                                    isDark
                                        ? 'bg-gray-700 text-white border-gray-600 hover:bg-gray-600'
                                        : 'bg-white text-gray-700 border-gray-300 hover:bg-gray-50'
                                }`}
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                disabled={!canSubmit}
                                className={`px-4 py-2 text-sm font-medium text-white border border-transparent rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors flex items-center gap-2 ${
                                    canSubmit
                                        ? 'bg-cyan-600 hover:bg-cyan-700 cursor-pointer'
                                        : 'bg-gray-500 cursor-not-allowed'
                                }`}
                            >
                                {(createMutation.isPending || updateMutation.isPending) ? (
                                    <>
                                        <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                        Saving...
                                    </>
                                ) : !htsCodeData?.id ? (
                                    <>
                                        <AlertCircle className="w-4 h-4" />
                                        Enter valid HTS code
                                    </>
                                ) : !formData.agreementId ? (
                                    <>
                                        <AlertCircle className="w-4 h-4" />
                                        Select agreement
                                    </>
                                ) : !rateReqs.rateTypeCode ? (
                                    <>
                                        <AlertCircle className="w-4 h-4" />
                                        Determining rate type...
                                    </>
                                ) : (
                                    <>
                                        <CheckCircle className="w-4 h-4" />
                                        {measure?.id ? 'Update' : 'Create'}
                                    </>
                                )}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    )
}