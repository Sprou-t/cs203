'use client'

import React, { useState, useEffect } from 'react'
import { useAuthorizedApi } from '@/lib/use-authorized-api'
import { TariffMeasure, Agreement, HtsCode } from '@/lib/api-client'
import { X } from 'lucide-react'

interface TariffMeasureFormProps {
    measure?: TariffMeasure
    isOpen: boolean
    onClose: () => void
    onSave: () => void
}

export function TariffMeasureForm({ measure, isOpen, onClose, onSave }: TariffMeasureFormProps) {
    const [formData, setFormData] = useState({
        htsCodeId: '',
        agreementId: '',
        rateTypeCode: '',
        adValRate: '',
        specificRate: '',
        otherRate: '',
        effectiveFrom: new Date().toISOString().split('T')[0],
    })
    const [loading, setLoading] = useState(false)
    const [saving, setSaving] = useState(false)
    const [agreements, setAgreements] = useState<Agreement[]>([])
    const [htsCodes, setHtsCodes] = useState<HtsCode[]>([])

    const api = useAuthorizedApi()

    // Load data when component mounts or measure changes
    useEffect(() => {
        if (isOpen) {
            loadData()
            if (measure) {
                setFormData({
                    htsCodeId: measure.htsCode?.id?.toString() || '',
                    agreementId: measure.agreement?.id?.toString() || '',
                    rateTypeCode: measure.rateTypeCode || '',
                    adValRate: measure.adValRate?.toString() || '',
                    specificRate: measure.specificRate?.toString() || '',
                    otherRate: measure.otherRate?.toString() || '',
                    effectiveFrom: measure.effectiveFrom ? new Date(measure.effectiveFrom).toISOString().split('T')[0] : new Date().toISOString().split('T')[0],
                })
            } else {
                setFormData({
                    htsCodeId: '',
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

    const loadData = async () => {
        setLoading(true)
        try {
            const [agreementsResponse, htsCodesResponse] = await Promise.all([
                api.getAgreements(0, 100),
                api.getHtsCodes(0, 100)
            ])
            setAgreements(agreementsResponse.content)
            setHtsCodes(htsCodesResponse.content)
        } catch (error) {
            console.error('Failed to load form data:', error)
            alert('Failed to load form data')
        } finally {
            setLoading(false)
        }
    }

    const handleSubmit = async (e: React.FormEvent) => {
        e.preventDefault()
        setSaving(true)

        try {
            const submitData: Omit<TariffMeasure, 'id' | 'createdAt' | 'updatedAt' | 'createdBy' | 'updatedBy'> = {
                htsCode: formData.htsCodeId ? {
                    id: parseInt(formData.htsCodeId),
                    htsCode: '',
                    briefDescription: '',
                    countryCode: ''
                } : undefined,
                agreement: formData.agreementId ? {
                    id: parseInt(formData.agreementId),
                    agreementName: '',
                    importIso3: '',
                    exportIso3: ''
                } : undefined,
                rateTypeCode: formData.rateTypeCode || undefined,
                adValRate: formData.adValRate ? parseFloat(formData.adValRate) : undefined,
                specificRate: formData.specificRate ? parseFloat(formData.specificRate) : undefined,
                otherRate: formData.otherRate ? parseFloat(formData.otherRate) : undefined,
                effectiveFrom: new Date(formData.effectiveFrom).toISOString(),
            }

            if (measure?.id) {
                await api.updateTariffMeasure(measure.id, submitData)
            } else {
                await api.createTariffMeasure(submitData)
            }

            alert(`Tariff measure ${measure?.id ? 'updated' : 'created'} successfully`)
            onSave()
            onClose()
        } catch (error) {
            console.error('Failed to save tariff measure:', error)
            alert(`Failed to ${measure?.id ? 'update' : 'create'} tariff measure`)
        } finally {
            setSaving(false)
        }
    }

    const handleInputChange = (field: string, value: string) => {
        setFormData(prev => ({
            ...prev,
            [field]: value
        }))
    }

    if (!isOpen) return null

    return (
        <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
            <div className="bg-white dark:bg-gray-800 rounded-lg p-6 max-w-2xl w-full mx-4 max-h-screen overflow-y-auto">
                <div className="flex items-center justify-between mb-6">
                    <h2 className="text-xl font-semibold text-gray-900 dark:text-white">
                        {measure?.id ? 'Edit' : 'Add'} Tariff Measure
                    </h2>
                    <button
                        onClick={onClose}
                        className="text-gray-400 hover:text-gray-600 dark:hover:text-gray-300"
                    >
                        <X className="h-6 w-6" />
                    </button>
                </div>

                {loading ? (
                    <div className="flex justify-center py-8">
                        <div className="text-gray-500">Loading form data...</div>
                    </div>
                ) : (
                    <form onSubmit={handleSubmit} className="space-y-6">
                        {/* HTS Code Selection */}
                        <div>
                            <label htmlFor="htsCodeId" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                HTS Code *
                            </label>
                            <select
                                id="htsCodeId"
                                value={formData.htsCodeId}
                                onChange={(e) => handleInputChange('htsCodeId', e.target.value)}
                                required
                                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                            >
                                <option value="">Select an HTS Code</option>
                                {htsCodes.map((htsCode) => (
                                    <option key={htsCode.id} value={htsCode.id}>
                                        {htsCode.htsCode} - {htsCode.briefDescription}
                                    </option>
                                ))}
                            </select>
                        </div>

                        {/* Agreement Selection */}
                        <div>
                            <label htmlFor="agreementId" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                Trade Agreement *
                            </label>
                            <select
                                id="agreementId"
                                value={formData.agreementId}
                                onChange={(e) => handleInputChange('agreementId', e.target.value)}
                                required
                                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                            >
                                <option value="">Select a Trade Agreement</option>
                                {agreements.map((agreement) => (
                                    <option key={agreement.id} value={agreement.id}>
                                        {agreement.agreementName} ({agreement.exportIso3} → {agreement.importIso3})
                                    </option>
                                ))}
                            </select>
                        </div>

                        {/* Rate Type Code */}
                        <div>
                            <label htmlFor="rateTypeCode" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                Rate Type Code
                            </label>
                            <select
                                id="rateTypeCode"
                                value={formData.rateTypeCode}
                                onChange={(e) => handleInputChange('rateTypeCode', e.target.value)}
                                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                            >
                                <option value="">Select Rate Type</option>
                                <option value="ADVAL">Ad Valorem</option>
                                <option value="SPECIFIC">Specific</option>
                                <option value="COMPOUND">Compound</option>
                                <option value="MIXED">Mixed</option>
                            </select>
                        </div>

                        {/* Rates */}
                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                            <div>
                                <label htmlFor="adValRate" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                    Ad Valorem Rate (%)
                                </label>
                                <input
                                    type="number"
                                    id="adValRate"
                                    step="0.0001"
                                    min="0"
                                    max="100"
                                    value={formData.adValRate}
                                    onChange={(e) => handleInputChange('adValRate', e.target.value)}
                                    className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                                    placeholder="0.0000"
                                />
                            </div>

                            <div>
                                <label htmlFor="specificRate" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                    Specific Rate
                                </label>
                                <input
                                    type="number"
                                    id="specificRate"
                                    step="0.0001"
                                    min="0"
                                    value={formData.specificRate}
                                    onChange={(e) => handleInputChange('specificRate', e.target.value)}
                                    className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                                    placeholder="0.0000"
                                />
                            </div>

                            <div>
                                <label htmlFor="otherRate" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                    Other Rate
                                </label>
                                <input
                                    type="number"
                                    id="otherRate"
                                    step="0.0001"
                                    min="0"
                                    value={formData.otherRate}
                                    onChange={(e) => handleInputChange('otherRate', e.target.value)}
                                    className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                                    placeholder="0.0000"
                                />
                            </div>
                        </div>

                        {/* Effective From Date */}
                        <div>
                            <label htmlFor="effectiveFrom" className="block text-sm font-medium text-gray-700 dark:text-gray-300">
                                Effective From Date *
                            </label>
                            <input
                                type="date"
                                id="effectiveFrom"
                                value={formData.effectiveFrom}
                                onChange={(e) => handleInputChange('effectiveFrom', e.target.value)}
                                required
                                className="mt-1 block w-full px-3 py-2 border border-gray-300 rounded-md shadow-sm focus:outline-none focus:ring-blue-500 focus:border-blue-500 dark:bg-gray-700 dark:border-gray-600 dark:text-white"
                            />
                        </div>

                        {/* Form Actions */}
                        <div className="flex justify-end gap-3 pt-6">
                            <button
                                type="button"
                                onClick={onClose}
                                className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white dark:border-gray-600 dark:hover:bg-gray-600"
                            >
                                Cancel
                            </button>
                            <button
                                type="submit"
                                disabled={saving}
                                className="px-4 py-2 text-sm font-medium text-white bg-blue-600 border border-transparent rounded-md hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed"
                            >
                                {saving ? 'Saving...' : (measure?.id ? 'Update' : 'Create')}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    )
}