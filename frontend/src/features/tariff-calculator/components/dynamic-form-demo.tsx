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
        <div className="min-h-screen bg-gray-50 p-8 font-sans">
            <div className="max-w-6xl mx-auto">
                {/* Header */}
                <div className="text-center mb-12">
                    <h1 className="text-4xl font-bold text-gray-900 mb-4">
                        Smart Tariff Calculator
                    </h1>
                    <p className="text-lg text-gray-500 max-w-2xl mx-auto leading-relaxed">
                        Experience our progressive disclosure form that adapts to your product classification
                        and automatically sets quantity units based on HTS code requirements.
                    </p>
                </div>

                {/* Features Grid */}
                <div className="grid grid-cols-1 md:grid-cols-3 gap-6 mb-12">
                    <div className="bg-white rounded-xl p-6 border border-gray-200 shadow-sm">
                        <Package className="w-8 h-8 text-cyan-500 mb-4" />
                        <h3 className="text-lg font-semibold text-gray-900 mb-2">
                            Progressive Disclosure
                        </h3>
                        <p className="text-sm text-gray-500 leading-6">
                            Quantity fields appear only after HTS code selection, reducing cognitive load and form complexity.
                        </p>
                    </div>

                    <div className="bg-white rounded-xl p-6 border border-gray-200 shadow-sm">
                        <Scale className="w-8 h-8 text-emerald-500 mb-4" />
                        <h3 className="text-lg font-semibold text-gray-900 mb-2">
                            Auto-Set Units
                        </h3>
                        <p className="text-sm text-gray-500 leading-6">
                            Quantity units are automatically determined from HTS code metadata, eliminating guesswork.
                        </p>
                    </div>

                    <div className="bg-white rounded-xl p-6 border border-gray-200 shadow-sm">
                        <DollarSign className="w-8 h-8 text-amber-500 mb-4" />
                        <h3 className="text-lg font-semibold text-gray-900 mb-2">
                            Smart Validation
                        </h3>
                        <p className="text-sm text-gray-500 leading-6">
                            Context-aware validation that adapts based on product requirements and tariff calculation needs.
                        </p>
                    </div>
                </div>

                {/* Main Form */}
                <div className="grid grid-cols-1 gap-8 items-start">
                    <div>
                        <DynamicTariffForm
                            onSubmit={handleSubmit}
                            initialData={{}}
                        />

                        {/* Demo Instructions */}
                        <div className="bg-white rounded-xl p-6 mt-6 border border-gray-200 shadow-sm">
                            <h3 className="text-lg font-semibold text-gray-900 mb-4 flex items-center gap-2">
                                <ArrowRight className="w-5 h-5 text-cyan-500" />
                                Try These Demo Steps
                            </h3>

                            <ol className="space-y-4">
                                <li className="flex items-start gap-3 p-3 bg-gray-50 rounded-lg">
                                    <span className="w-6 h-6 bg-cyan-500 text-white rounded-full flex items-center justify-center text-xs font-semibold flex-shrink-0">
                                        1
                                    </span>
                                    <div>
                                        <strong className="text-gray-900">Click "Fill Test Data"</strong>
                                        <div className="text-sm text-gray-500 mt-1">
                                            Watch how the form populates with sample coffee import data
                                        </div>
                                    </div>
                                </li>

                                <li className="flex items-start gap-3 p-3 bg-gray-50 rounded-lg">
                                    <span className="w-6 h-6 bg-emerald-500 text-white rounded-full flex items-center justify-center text-xs font-semibold flex-shrink-0">
                                        2
                                    </span>
                                    <div>
                                        <strong className="text-gray-900">Observe Progressive Disclosure</strong>
                                        <div className="text-sm text-gray-500 mt-1">
                                            Notice how the quantity section appears with smooth animation after HTS selection
                                        </div>
                                    </div>
                                </li>

                                <li className="flex items-start gap-3 p-3 bg-gray-50 rounded-lg">
                                    <span className="w-6 h-6 bg-amber-500 text-white rounded-full flex items-center justify-center text-xs font-semibold flex-shrink-0">
                                        3
                                    </span>
                                    <div>
                                        <strong className="text-gray-900">Check Auto-Set Units</strong>
                                        <div className="text-sm text-gray-500 mt-1">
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
                    <div className="fixed top-8 right-8 bg-emerald-500 text-white p-4 rounded-xl shadow-lg z-50 flex items-center gap-3 animate-slide-in">
                        <CheckCircle className="w-5 h-5" />
                        <div>
                            <div className="font-semibold mb-1">
                                Form Submitted Successfully!
                            </div>
                            <div className="text-sm opacity-90">
                                Data: {submittedData?.htsCode} - ${submittedData?.customsValue}
                            </div>
                        </div>
                    </div>
                )}
            </div>
        </div>
    )
}