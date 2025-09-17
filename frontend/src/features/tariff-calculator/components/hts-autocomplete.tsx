'use client'

import { useState, useEffect, useRef } from 'react'
import { useTheme } from 'next-themes'
import { Search, X, ChevronDown } from 'lucide-react'
import { api, type HtsSuggestion } from '@/lib/api-client'

interface HtsAutocompleteProps {
    value: string
    onChange: (value: string) => void
    productName: string
    productDescription: string
    destinationCountry: string
    originCountry: string
    placeholder?: string
    disabled?: boolean
    error?: string
}

export function HtsAutocomplete({
    value,
    onChange,
    productName,
    productDescription,
    destinationCountry,
    originCountry,
    placeholder = "Enter HTS code or search...",
    disabled = false,
    error
}: HtsAutocompleteProps) {
    const { resolvedTheme } = useTheme()
    const [mounted, setMounted] = useState(false)
    const [isOpen, setIsOpen] = useState(false)
    const [suggestions, setSuggestions] = useState<HtsSuggestion[]>([])
    const [loading, setLoading] = useState(false)
    const [searchTerm, setSearchTerm] = useState(value)

    const dropdownRef = useRef<HTMLDivElement>(null)
    const inputRef = useRef<HTMLInputElement>(null)

    useEffect(() => {
        setMounted(true)
    }, [])

    useEffect(() => {
        setSearchTerm(value)
    }, [value])

    const isDark = mounted ? resolvedTheme === 'dark' : true

    const searchHtsCodes = async () => {
        if (!productName || !destinationCountry) return

        try {
            setLoading(true)
            const response = await api.suggestHtsCodes({
                productName,
                productDescription: productDescription || '',
                destinationCountry,
                originCountry: originCountry || '',
                limit: 8
            })

            setSuggestions(response.suggestions || [])
            if ((response.suggestions?.length || 0) > 0) {
                setIsOpen(true)
            }
        } catch (error) {
            console.error('Failed to fetch HTS suggestions:', error)
            setSuggestions([])
        } finally {
            setLoading(false)
        }
    }

    // Debounced search when user types (1 second delay to prevent excessive API calls)
    useEffect(() => {
        const timer = setTimeout(() => {
            if (searchTerm && productName && destinationCountry && searchTerm !== value) {
                // Only search if we have meaningful input
                if (productName.trim().length >= 3) {
                    searchHtsCodes()
                }
            }
        }, 1000) // Increased from 300ms to 1 second

        return () => clearTimeout(timer)
    }, [searchTerm, productName, productDescription, destinationCountry, originCountry, value])

    // Auto-suggest on field changes (when no current value or value changes)
    useEffect(() => {
        if (productName && destinationCountry) {
            searchHtsCodes()
        }
    }, [productName, productDescription, destinationCountry, originCountry])

    // Close dropdown on outside click
    useEffect(() => {
        function handleClickOutside(event: MouseEvent) {
            if (dropdownRef.current && !dropdownRef.current.contains(event.target as Node)) {
                setIsOpen(false)
            }
        }

        document.addEventListener('mousedown', handleClickOutside)
        return () => document.removeEventListener('mousedown', handleClickOutside)
    }, [])

    const handleInputChange = (e: React.ChangeEvent<HTMLInputElement>) => {
        const newValue = e.target.value
        setSearchTerm(newValue)
        onChange(newValue)

        if (newValue) {
            setIsOpen(true)
        }
    }

    const handleSuggestionSelect = (suggestion: HtsSuggestion) => {
        setSearchTerm(suggestion.htsCode)
        onChange(suggestion.htsCode)
        setIsOpen(false)
        inputRef.current?.blur()
    }

    const clearInput = () => {
        setSearchTerm('')
        onChange('')
        setIsOpen(false)
        inputRef.current?.focus()
    }

    const inputStyle = {
        width: '100%',
        padding: '0.75rem',
        paddingRight: '5rem',
        borderRadius: '0.5rem',
        border: `1px solid ${error ? '#ef4444' : (isDark ? '#374151' : '#d1d5db')}`,
        backgroundColor: isDark ? '#1f2937' : '#ffffff',
        color: isDark ? '#ffffff' : '#1f2937',
        fontSize: '0.875rem',
        transition: 'all 0.3s ease',
        outline: 'none',
        boxSizing: 'border-box' as const
    }

    const dropdownStyle = {
        position: 'absolute' as const,
        top: '100%',
        left: 0,
        right: 0,
        backgroundColor: isDark ? '#1f2937' : '#ffffff',
        border: `1px solid ${isDark ? '#374151' : '#d1d5db'}`,
        borderRadius: '0.5rem',
        boxShadow: '0 4px 6px -1px rgba(0, 0, 0, 0.1)',
        zIndex: 50,
        maxHeight: '300px',
        overflowY: 'auto' as const
    }

    const suggestionStyle = (isHovered: boolean) => ({
        padding: '0.75rem',
        borderBottom: `1px solid ${isDark ? '#374151' : '#e5e7eb'}`,
        cursor: 'pointer',
        backgroundColor: isHovered
            ? (isDark ? '#374151' : '#f3f4f6')
            : 'transparent',
        transition: 'background-color 0.2s ease'
    })

    return (
        <div ref={dropdownRef} style={{ position: 'relative', width: '100%' }}>
            <div style={{ position: 'relative' }}>
                <input
                    ref={inputRef}
                    type="text"
                    value={searchTerm}
                    onChange={handleInputChange}
                    onFocus={() => suggestions.length > 0 && setIsOpen(true)}
                    placeholder={placeholder}
                    disabled={disabled}
                    style={inputStyle}
                />

                <div style={{
                    position: 'absolute',
                    right: '0.75rem',
                    top: '50%',
                    transform: 'translateY(-50%)',
                    display: 'flex',
                    alignItems: 'center',
                    gap: '0.25rem'
                }}>
                    {loading && (
                        <div
                            style={{
                                width: '1rem',
                                height: '1rem',
                                border: '2px solid',
                                borderColor: isDark ? '#374151' : '#d1d5db',
                                borderTopColor: '#06b6d4',
                                borderRadius: '50%',
                                animation: 'spin 1s linear infinite'
                            }}
                        />
                    )}

                    {searchTerm && !loading && (
                        <button
                            type="button"
                            onClick={clearInput}
                            style={{
                                color: isDark ? '#9ca3af' : '#6b7280',
                                background: 'none',
                                border: 'none',
                                cursor: 'pointer',
                                padding: '0.125rem',
                                display: 'flex',
                                alignItems: 'center'
                            }}
                        >
                            <X style={{ width: '0.875rem', height: '0.875rem' }} />
                        </button>
                    )}

                    <button
                        type="button"
                        onClick={searchHtsCodes}
                        disabled={!productName || !destinationCountry || loading}
                        style={{
                            color: isDark ? '#9ca3af' : '#6b7280',
                            background: 'none',
                            border: 'none',
                            cursor: !productName || !destinationCountry || loading ? 'not-allowed' : 'pointer',
                            padding: '0.125rem',
                            display: 'flex',
                            alignItems: 'center',
                            opacity: !productName || !destinationCountry ? 0.5 : 1
                        }}
                    >
                        <Search style={{ width: '0.875rem', height: '0.875rem' }} />
                    </button>
                </div>
            </div>

            {isOpen && suggestions.length > 0 && (
                <div style={dropdownStyle}>
                    {suggestions.map((suggestion, index) => (
                        <div
                            key={`${suggestion.htsCode}-${index}`}
                            onClick={() => handleSuggestionSelect(suggestion)}
                            onMouseEnter={(e) => {
                                e.currentTarget.style.backgroundColor = isDark ? '#374151' : '#f3f4f6'
                            }}
                            onMouseLeave={(e) => {
                                e.currentTarget.style.backgroundColor = 'transparent'
                            }}
                            style={suggestionStyle(false)}
                        >
                            <div style={{
                                display: 'flex',
                                justifyContent: 'space-between',
                                alignItems: 'flex-start',
                                gap: '0.5rem'
                            }}>
                                <div style={{ flex: 1 }}>
                                    <div style={{
                                        fontWeight: '600',
                                        color: isDark ? '#ffffff' : '#1f2937',
                                        fontSize: '0.875rem',
                                        marginBottom: '0.125rem'
                                    }}>
                                        {suggestion.htsCode}
                                    </div>
                                    <div style={{
                                        fontSize: '0.75rem',
                                        color: isDark ? '#d1d5db' : '#4b5563',
                                        lineHeight: '1.2',
                                        marginBottom: '0.125rem'
                                    }}>
                                        {suggestion.description}
                                    </div>
                                    <div style={{
                                        fontSize: '0.625rem',
                                        color: isDark ? '#9ca3af' : '#6b7280',
                                        fontStyle: 'italic'
                                    }}>
                                        {suggestion.matchReason}
                                    </div>
                                </div>
                                <div style={{
                                    backgroundColor: '#06b6d4',
                                    color: '#ffffff',
                                    padding: '0.125rem 0.375rem',
                                    borderRadius: '0.25rem',
                                    fontSize: '0.625rem',
                                    fontWeight: '600',
                                    flexShrink: 0
                                }}>
                                    {suggestion.matchScore}
                                </div>
                            </div>
                        </div>
                    ))}
                </div>
            )}

            <style jsx>{`
        @keyframes spin {
          to { transform: rotate(360deg); }
        }
      `}</style>
        </div>
    )
}