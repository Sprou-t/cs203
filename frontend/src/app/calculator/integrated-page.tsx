'use client'

import { useUser } from '@clerk/nextjs'
import { useRouter } from 'next/navigation'
import { useTheme } from 'next-themes'
import { useEffect, useState } from 'react'
import { DynamicTariffForm } from '@/features/tariff-calculator/components/dynamic-tariff-form'
import { ShippingInfoFormComponent } from '@/features/tariff-calculator/components/shipping-info-form'
import { ShippingInfoForm } from '@/features/tariff-calculator/schema/calculator-schema'
import { CheckCircle, ArrowRight, Calculator, Truck, FileText, Landmark, Package, Save, History } from 'lucide-react'
import { CalculateCustomsResponse, ShippingInfoResponse, type CalculateTariffResponse } from '@/lib/api-client'
import { mapFormsToCalculateCustomsRequest, mapFormsToCalculateTariffRequest, mapFormsToShippingInfoRequest } from '@/features/tariff-calculator/utils/mappers'
import { mapDynamicFormToSchemas, type DynamicTariffForm as DynamicFormData } from '@/features/tariff-calculator/utils/dynamic-form-mapper'
import { useAuthorizedApi } from '@/lib/use-authorized-api'
import { NumberTicker } from '@/components/ui/number-ticker'
import { custom, set } from 'zod'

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
    const [tariffResult, setTariffResult] = useState<CalculateTariffResponse | null>(null)
    const [isSaved, setIsSaved] = useState(false)
    const [saveMessage, setSaveMessage] = useState('')
    const [customsResult, setCustomsResult] = useState<CalculateCustomsResponse | null>(null)
    const [shippingResult, setShippingResult] = useState<ShippingInfoResponse | null>(null)
    const authorizedApi = useAuthorizedApi()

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
                className={`flex items-center justify-center min-h-screen ${
                    isDark ? 'bg-gray-900' : 'bg-white'
                }`}
            >
                <div className={isDark ? 'text-white' : 'text-gray-900'}>Loading...</div>
            </div>
        )
    }

    if (!isSignedIn) {
        return null
    }

    const isResultReady = () => Boolean(tariffResult && customsResult && shippingResult)

    const handleDynamicFormSubmit = (data: DynamicFormData) => {
        console.log('🎯 Dynamic form submitted:', data)
        setDynamicFormData(data)
        setCurrentStep(2)
        setIsSaved(false)
        setSaveMessage('')
    }

    const handleShippingInfoSubmit = async (data: ShippingInfoForm) => {
        console.log('🚀 Calculate Tariffs button clicked!', data)
        console.log('🔍 Current dynamic form data:', dynamicFormData)
        setShippingData(data)
        setError(null)
        setTariffResult(null)
        setCustomsResult(null)
        setShippingResult(null)
        setFieldErrors(null)

        if (!dynamicFormData) {
            console.log('❌ No dynamic form data found')
            setError('Please complete product information first.')
            return
        }
        console.log('✅ Dynamic form data is available:', dynamicFormData)

        try {
            setLoading(true)
            console.log('📦 Dynamic form data:', dynamicFormData)
            console.log('🚢 Shipping data:', data)

            // Convert dynamic form data to old schema format
            const { productInfo, shippingInfo } = mapDynamicFormToSchemas(dynamicFormData)

            // Use the provided shipping data instead of the mapped default
            const finalShippingInfo = { ...shippingInfo, ...data }

            const tariffPayload = mapFormsToCalculateTariffRequest(productInfo, finalShippingInfo)
            console.log('📋 API payload:', tariffPayload)

            const shippingPayload = mapFormsToShippingInfoRequest(productInfo, finalShippingInfo)
            console.log('🚚 Shipping API payload:', shippingPayload)

            const customsResp = mapFormsToCalculateCustomsRequest(productInfo, finalShippingInfo)
            console.log('📦 Customs API payload:', customsResp)

            console.log('🌐 Calling backend API for tariff...')
            console.log('Tariff API URL: /api/v1/tariffs/calculate')
            console.log('Tariff payload:', JSON.stringify(tariffPayload))
            try {
                const tariffResp = await authorizedApi.calculateTariff(tariffPayload)
                console.log('✅ Tariff API successful response:', tariffResp)
                setTariffResult(tariffResp)
            } catch (tariffErr) {
                console.error('❌ Tariff API error:', tariffErr)
                throw tariffErr
            }

            console.log('🌐 Calling backend API for customs...')
            console.log('Customs API URL: /api/v1/customs/calculate')
            console.log('Customs payload:', JSON.stringify(customsResp))
            try {
                const customsResponse = await authorizedApi.getCustoms(customsResp)
                console.log('✅ Customs API successful response:', customsResponse)
                setCustomsResult(customsResponse)
            } catch (customsErr) {
                console.error('❌ Customs API error:', customsErr)
                throw customsErr
            }

            console.log('🌐 Calling backend API for shipping info...')
            console.log('Shipping API URL: /api/v1/freight/calculate')
            console.log('Shipping payload:', JSON.stringify(shippingPayload))
            try {
                const shippingResp = await authorizedApi.getShippingInfo(shippingPayload)
                console.log('✅ Shipping API successful response:', shippingResp)
                setShippingResult(shippingResp)
            } catch (shippingErr) {
                console.error('❌ Shipping API error:', shippingErr)
                throw shippingErr
            }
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

    const handleRestart = () => {
        setCurrentStep(1)
        setDynamicFormData(null)
        setShippingData(null)
        setCustomsResult(null)
        setTariffResult(null)
        setShippingResult(null)
        setError(null)
        setFieldErrors(null)
        setIsSaved(false)
        setSaveMessage('')
    }
    
    const handleSaveCalculation = () => {
        if (!isResultReady() || !dynamicFormData) return


        const calculationToSave = {
            id: new Date().toISOString(),
            productName: dynamicFormData.productName,
            tradeRoute: `${dynamicFormData.exportCountry} → ${dynamicFormData.importCountry}`,
            totalDuty: customsResult!.total + shippingResult!.freightCost + tariffResult!.totalDuty, // insurance to add
            breakdown: {
                adValorem: tariffResult!.adValPortion,
                specific: tariffResult!.specificPortion,
                mpf: customsResult!.mpfPortion,
                hmf: customsResult!.hmfPortion,
                shipping: shippingResult!.freightCost,
                // insurance to add
            },
            timestamp: new Date().toLocaleString(),
        }

        try {
            const savedCalculations = JSON.parse(localStorage.getItem('tariffCalculations') || '[]')
            savedCalculations.unshift(calculationToSave)
            localStorage.setItem('tariffCalculations', JSON.stringify(savedCalculations))
            setIsSaved(true)
            setSaveMessage('Calculation saved!')
            setTimeout(() => setSaveMessage(''), 3000)
        } catch (e) {
            console.error('Failed to save calculation:', e)
            setSaveMessage('Error saving calculation.')
            setTimeout(() => setSaveMessage(''), 3000)
        }
    }

    const steps = [
        { number: 1, title: 'Product Classification', completed: dynamicFormData !== null, icon: Calculator },
        { number: 2, title: 'Shipping Terms', completed: shippingData !== null, icon: Truck },
        { number: 3, title: 'Duty Calculation', completed: !!(isResultReady()), icon: CheckCircle },
    ]

    return (
        <div className={`min-h-screen transition-colors duration-300 ${isDark ? 'bg-gray-900' : 'bg-gray-50'}`}>
            <div className="container px-4 py-8 mx-auto max-w-4xl">
                {/* Header */}
                <div className="mb-8 text-center">
                    <h1 className="mb-2 text-4xl font-bold text-cyan-500">
                        Smart Tariff Calculator
                    </h1>
                    <p className={`text-lg max-w-2xl mx-auto ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                        Calculate import duties and fees for your international shipments with our intelligent form that adapts to your product type.
                    </p>
                </div>

                {/* Progress Steps */}
                <div className="mb-8">
                    <div className="flex items-center justify-center gap-4 flex-wrap">
                        {steps.map((step, index) => (
                            <div key={step.number} className="flex items-center gap-4">
                                <div className="flex items-center gap-3">
                                    <div
                                        className={`w-12 h-12 rounded-full flex items-center justify-center text-sm font-semibold transition-all duration-300 ${
                                            step.completed ? 'bg-emerald-500 text-white' :
                                            currentStep === step.number ? 'bg-cyan-500 text-white' :
                                            isDark ? 'bg-gray-600 text-gray-400' : 'bg-gray-200 text-gray-500'
                                        }`}
                                    >
                                        {step.completed ? <CheckCircle className="w-6 h-6" /> : <step.icon className="w-6 h-6" />}
                                    </div>
                                    <div className="text-left">
                                        <div className={`text-sm font-semibold ${step.completed || currentStep === step.number ? 'text-cyan-500' : isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                            {step.title}
                                        </div>
                                        <div className={`text-xs mt-0.5 ${isDark ? 'text-gray-500' : 'text-gray-400'}`}>
                                            {step.number === 1 && 'HTS code, countries, value, quantities'}
                                            {step.number === 2 && 'Shipping method, incoterms'}
                                            {step.number === 3 && 'Import duty & fee breakdown'}
                                        </div>
                                    </div>
                                </div>
                                {index < steps.length - 1 && <ArrowRight className={`w-5 h-5 flex-shrink-0 ${isDark ? 'text-gray-600' : 'text-gray-300'}`} />}
                            </div>
                        ))}
                    </div>
                </div>

                {/* Form Content */}
                <div>
                    {currentStep === 1 && (
                        <DynamicTariffForm onSubmit={handleDynamicFormSubmit} initialData={dynamicFormData || {}} />
                    )}
                    {currentStep === 2 && (
                        <ShippingInfoFormComponent onSubmit={handleShippingInfoSubmit} onBack={handleBackToDynamicForm} initialData={shippingData || undefined} />
                    )}
                </div>

                {/* Loading / Error */}
                {(loading || error || fieldErrors) && (
                    <div className={`p-4 mt-6 rounded-xl border shadow-sm ${isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'}`}>
                        {loading && (
                            <div className={`flex items-center gap-3 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                                <div className="w-5 h-5 border-2 border-cyan-500 border-t-transparent rounded-full animate-spin" />
                                Calculating tariff with optimal duty selection...
                            </div>
                        )}
                        {error && <div className="flex items-center gap-2 text-red-500"><span className="text-xl">⚠️</span>{error}</div>}
                        {fieldErrors && (
                            <div className="mt-2">
                                <div className={`font-semibold ${isDark ? 'text-red-300' : 'text-red-700'}`}>Validation errors:</div>
                                <ul className={`mt-2 pl-4 ${isDark ? 'text-red-300' : 'text-red-700'}`}>
                                    {Object.entries(fieldErrors).map(([field, msg]) => <li key={field} className="mb-1"><strong>{field}</strong>: {msg}</li>)}
                                </ul>
                            </div>
                        )}
                    </div>
                )}
                
                {/* Product Summary */}
                {dynamicFormData && currentStep >= 2 && (
                    <div className={`p-6 mt-6 border rounded-xl ${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'}`}>
                        <h3 className={`text-lg font-semibold mb-4 flex items-center gap-2 ${isDark ? 'text-white' : 'text-gray-900'}`}>
                            <Calculator className="w-5 h-5 text-cyan-500" />
                            Product Summary
                        </h3>
                        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4 gap-4 text-sm">
                            <div>
                                <span className={`font-medium ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>Product:</span>
                                <div className={`font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>{dynamicFormData.productName || 'Not specified'}</div>
                            </div>
                            <div>
                                <span className={`font-medium ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>Trade Route:</span>
                                <div className={`font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>{dynamicFormData.exportCountry} → {dynamicFormData.importCountry}</div>
                            </div>
                            <div>
                                <span className={`font-medium ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>HTS Code:</span>
                                <div className={`font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>{dynamicFormData.htsCode}</div>
                            </div>
                            <div>
                                <span className={`font-medium ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>Customs Value:</span>
                                <div className={`font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>${parseFloat(dynamicFormData.customsValue).toLocaleString()}</div>
                            </div>
                            {dynamicFormData.quantity && (
                                <div>
                                    <span className={`font-medium ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>Quantity:</span>
                                    <div className={`font-semibold ${isDark ? 'text-white' : 'text-gray-900'}`}>{dynamicFormData.quantity} {dynamicFormData.quantity2 ? `+ ${dynamicFormData.quantity2}` : ''}</div>
                                </div>
                            )}
                        </div>
                    </div>
                )}

                {/* Result */}
                {isResultReady() && currentStep === 3 && (
                    <div
                        className={`p-8 mt-8 border rounded-2xl shadow-md ${
                            isDark ? 'bg-gray-800 border-gray-600' : 'bg-white border-gray-200'
                        }`}
                    >
                        <h3
                            className={`text-2xl font-bold mb-6 flex items-center gap-3 ${
                                isDark ? 'text-white' : 'text-gray-900'
                            }`}
                        >
                            <CheckCircle className="w-7 h-7 text-emerald-500" />
                            Tariff Calculation Result
                        </h3>
                        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mb-6">
                            <div className={`p-4 rounded-lg ${
                                isDark ? 'bg-gray-600' : 'bg-slate-50'
                            }`}>
                                <div className={`text-sm mb-1 ${
                                    isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>HTS Code</div>
                                <div className={`font-semibold ${
                                    isDark ? 'text-white' : 'text-gray-900'
                                }`}>{tariffResult!.htsCode}</div>
                            </div>
                            <div className={`p-4 rounded-lg ${
                                isDark ? 'bg-gray-600' : 'bg-slate-50'
                            }`}>
                                <div className={`text-sm mb-1 ${
                                    isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>Agreement</div>
                                <div className={`font-semibold ${
                                    isDark ? 'text-white' : 'text-gray-900'
                                }`}>{tariffResult!.agreement}</div> 
                            </div>
                            <div className={`p-4 rounded-lg ${
                                isDark ? 'bg-gray-600' : 'bg-slate-50'
                            }`}>
                                <div className={`text-sm mb-1 ${
                                    isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>Rate Type</div>
                                <div className={`font-semibold ${
                                    isDark ? 'text-white' : 'text-gray-900'
                                }`}>{tariffResult!.rateTypeCode}</div>
                            </div>
                            <div className={`p-4 rounded-lg ${
                                isDark ? 'bg-gray-600' : 'bg-slate-50'
                            }`}>
                                <div className={`text-sm mb-1 ${
                                    isDark ? 'text-gray-400' : 'text-gray-500'
                                }`}>Customs Value</div>
                                <div className={`font-semibold ${
                                    isDark ? 'text-white' : 'text-gray-900'
                                }`}>
                                    ${typeof tariffResult!.customsValue === 'number' ? tariffResult!.customsValue.toFixed(2) : tariffResult!.customsValue}
                                </div>
                            </div>
                        </div>

                        {/* Duty Breakdown */}
                        <div className={`p-6 rounded-xl border ${ 
                            isDark ? 'bg-emerald-900 border-emerald-700' : 'bg-emerald-50 border-emerald-400'
                        }`}>
                            <h4 className={`text-lg font-semibold mb-4 ${
                                isDark ? 'text-emerald-200' : 'text-emerald-700'
                            }`}>
                                Duty Breakdown
                            </h4>
                            <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-3">
                                <div>
                                    <span className={`text-sm ${
                                        isDark ? 'text-emerald-300' : 'text-emerald-600'
                                    }`}>Ad Valorem:</span>
                                    <div className={`font-semibold ${
                                        isDark ? 'text-white' : 'text-emerald-700'
                                    }`}>{tariffResult!.adValPortion}</div>
                                </div>
                                <div>
                                    <span className={`text-sm ${
                                        isDark ? 'text-emerald-300' : 'text-emerald-600'
                                    }`}>Specific:</span>
                                    <div className={`font-semibold ${
                                        isDark ? 'text-white' : 'text-emerald-700'
                                    }`}>{tariffResult!.specificPortion}</div> 
                                </div>
                                <div>
                                    <span className={`text-sm ${
                                        isDark ? 'text-emerald-300' : 'text-emerald-600'
                                    }`}>MPF:</span>
                                    <div className={`font-semibold ${
                                        isDark ? 'text-white' : 'text-emerald-700'
                                    }`}>{customsResult!.mpfPortion}</div>
                                </div>
                                <div>
                                    <span className={`text-sm ${
                                        isDark ? 'text-emerald-300' : 'text-emerald-600'
                                    }`}>HMF:</span>
                                    <div className={`font-semibold ${
                                        isDark ? 'text-white' : 'text-emerald-700'
                                    }`}>{customsResult!.hmfPortion}</div>
                                </div>
                                <div className={`p-3 rounded-lg border ${ 
                                    isDark ? 'bg-emerald-700 border-emerald-400' : 'bg-white border-emerald-700'
                                }`}>
                                    <span className={`text-sm font-semibold ${
                                        isDark ? 'text-emerald-300' : 'text-emerald-700'
                                    }`}>Total Duty:</span>
                                    <div className={`text-xl font-bold ${
                                        isDark ? 'text-white' : 'text-emerald-700'
                                    }`}>
                                        {tariffResult!.totalDuty + customsResult!.total + shippingResult!.freightCost} {/* + insurance to add */}
                                    </div>
                                    <p className={`text-2xl font-semibold ${isDark ? 'text-gray-200' : 'text-gray-600'}`}>{customsResult!.mpfPortion}</p>
                                </div>
                            </div>
                        </div>

                        {/* Action Buttons */}
                        <div className="flex flex-col sm:flex-row items-center justify-center gap-4 pt-6 border-t border-dashed">
                            <button
                                onClick={handleSaveCalculation}
                                disabled={isSaved}
                                className={`w-full sm:w-auto flex items-center justify-center gap-2 px-6 py-3 text-sm font-semibold rounded-lg transition-all duration-200 ${
                                    isSaved 
                                    ? (isDark ? 'bg-emerald-600 text-white' : 'bg-emerald-500 text-white') 
                                    : (isDark ? 'bg-gray-600 hover:bg-gray-500 text-white' : 'bg-gray-700 hover:bg-gray-800 text-white')
                                } disabled:opacity-70 disabled:cursor-not-allowed`}
                            >
                                <Save className="w-4 h-4" />
                                {isSaved ? 'Saved!' : 'Save Calculation'}
                            </button>
                            <button
                                onClick={handleRestart}
                                className={`w-full sm:w-auto flex items-center justify-center gap-2 px-6 py-3 text-sm font-semibold rounded-lg transition-colors ${isDark ? 'bg-cyan-600 hover:bg-cyan-700 text-white' : 'bg-cyan-500 hover:bg-cyan-600 text-white'}`}
                            >
                                <History className="w-4 h-4" />
                                Start New Calculation
                            </button>
                        </div>
                        {saveMessage && <p className="text-center text-sm text-emerald-500 mt-4">{saveMessage}</p>}
                    </div>
                )}
            </div>
        </div>
    )
}
