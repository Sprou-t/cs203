'use client'

import React from 'react'
import { useTheme } from 'next-themes'
import { useRateTypeCodesQuery } from '@/lib/api-hooks'

interface RateTypeSelectProps {
    value: string
    onChange: (value: string) => void
    label?: string
    placeholder?: string
    required?: boolean
    disabled?: boolean
    error?: string
}

// Rate type code descriptions mapping
const getRateTypeDescription = (code: string): string => {
    // Clean the code (remove .0000 suffixes)
    const cleanCode = code.replace(/\.0+$/, '')

    // Handle numeric rate type codes (0-7) from database
    switch (cleanCode) {
        case '0':
            return 'Duty-free product'
        case '1':
            return 'Duty based on weight'
        case '2':
            return 'Duty based on quantity'
        case '3':
            return 'Duty on both measurements'
        case '4':
            return 'Compound rate (weight/quantity + value)'
        case '5':
            return 'Compound rate (quantity + value)'
        case '6':
            return 'Complex duty (all measurements + value)'
        case '7':
            return 'Ad Valorem (percentage of value)'
        case '9':
            return 'Special rate'
        // Handle letter-based codes
        case 'AD':
        case 'ADVAL':
            return 'Ad Valorem (percentage of value)'
        case 'SP':
        case 'SPECIFIC':
            return 'Specific (fixed amount per unit)'
        case 'CP':
        case 'COMPOUND':
            return 'Compound (ad valorem + specific)'
        case 'MX':
        case 'MIXED':
            return 'Mixed (higher of ad valorem or specific)'
        case 'FR':
        case 'FREE':
            return 'Free (duty-free)'
        case 'IL':
            return 'In-line rate'
        case 'K':
            return 'Kilogram rate'
        case 'N':
            return 'Number rate'
        case 'Q':
            return 'Quantity rate'
        case 'T':
            return 'Ton rate'
        case 'X':
            return 'Special calculation'
        default:
            return 'Other rate type'
    }
}

export function RateTypeSelect({
    value,
    onChange,
    placeholder = 'Select rate type...',
    required = false,
    disabled = false,
    error
}: RateTypeSelectProps) {
    const { resolvedTheme } = useTheme()
    const isDark = resolvedTheme === 'dark'

    const { data: rateTypeCodes, isLoading } = useRateTypeCodesQuery()

    // Clean and deduplicate rate type codes
    const uniqueRateTypes = React.useMemo(() => {
        if (!rateTypeCodes) return []

        const seen = new Set<string>()
        return rateTypeCodes
            .map(code => {
                // Remove trailing .0000 for display purposes
                const cleanCode = code.replace(/\.0+$/, '')
                return { original: code, clean: cleanCode }
            })
            .filter(({ clean }) => {
                if (seen.has(clean.toUpperCase())) return false
                seen.add(clean.toUpperCase())
                return true
            })
            .sort((a, b) => a.clean.localeCompare(b.clean))
    }, [rateTypeCodes])

    return (
        <div>
            {isLoading ? (
                <div className={`flex items-center gap-2 text-xs ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                    <div className="w-3.5 h-3.5 border-2 border-current border-t-transparent rounded-full animate-spin" />
                    Loading rate types...
                </div>
            ) : (
                <select
                    value={value}
                    onChange={(e) => onChange(e.target.value)}
                    required={required}
                    disabled={disabled}
                    className={`block w-full px-3 py-2 border rounded-md shadow-sm focus:outline-none focus:ring-cyan-500 focus:border-cyan-500 transition-colors ${error ? 'border-red-500' : ''
                        } ${disabled ? 'opacity-50 cursor-not-allowed' : ''
                        } ${isDark
                            ? 'bg-gray-700 border-gray-600 text-white'
                            : 'bg-white border-gray-300 text-gray-900'
                        }`}
                >
                    <option value="">{placeholder}</option>
                    {uniqueRateTypes.map(({ original, clean }) => (
                        <option key={original} value={original}>
                            {clean} - {getRateTypeDescription(clean)}
                        </option>
                    ))}
                </select>
            )}

            {error && (
                <p className="mt-1 text-sm text-red-500">{error}</p>
            )}
        </div>
    )
}