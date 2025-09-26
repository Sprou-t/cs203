'use client'

import { useState, useEffect, useCallback, useMemo } from 'react';
import Link from 'next/link';
import { useTheme } from 'next-themes';
import { getTariffMeasures, TariffMeasure, TariffMeasuresResponse } from '@/lib/api-client';
import { CountrySelect } from '@/components/ui/country-select';
import { useAgreementNamesQuery, useRateTypeCodesQuery } from "@/lib/api-hooks";
import { ArrowLeft, RefreshCw, ChevronLeft, ChevronRight, Search, Filter, X } from 'lucide-react';

interface FilterState {
    search: string;
    agreement: string;
    countryCode: string;
    rateType: string;
}

export default function TariffMeasuresPage() {
    const [tariffMeasures, setTariffMeasures] = useState<TariffMeasure[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [currentPage, setCurrentPage] = useState(0);
    const [totalPages, setTotalPages] = useState(0);
    const [totalElements, setTotalElements] = useState(0);
    const [mounted, setMounted] = useState(false);

    const [searchTerm, setSearchTerm] = useState('');
    const [isSearching, setIsSearching] = useState(false);

    // API pagination state
    const [apiPage, setApiPage] = useState(0);
    const [apiPageSize] = useState(20);

    // Filter state
    const [filters, setFilters] = useState<FilterState>({
        search: '',
        agreement: '',
        countryCode: '',
        rateType: ''
    });

    // Client-side filtered data for display
    const [filteredMeasures, setFilteredMeasures] = useState<TariffMeasure[]>([]);

    // Debounced search state
    const [searchDebounce, setSearchDebounce] = useState('');
    const [appliedFilters, setAppliedFilters] = useState<FilterState>({
        search: '',
        agreement: '',
        countryCode: '',
        rateType: ''
    });

    const { resolvedTheme } = useTheme();

    useEffect(() => {
        setMounted(true);
    }, []);

    const isDark = mounted ? resolvedTheme === 'dark' : true;

    // Reset to first page when filters change
    useEffect(() => {
        setCurrentPage(0);
    }, [appliedFilters]);

    const fetchTariffMeasures = useCallback(async () => {
        try {
            setLoading(true);
            setError(null);

            // Use server-side filtering - send filters to backend
            const response: TariffMeasuresResponse = await getTariffMeasures(
                currentPage,
                10,
                {
                    search: appliedFilters.search || undefined,
                    agreement: appliedFilters.agreement || undefined,
                    countryCode: appliedFilters.countryCode || undefined,
                    rateType: appliedFilters.rateType || undefined,
                }
            );

            // No more client-side filtering - backend does it all
            setTariffMeasures(response.content);
            setFilteredMeasures(response.content);
            setTotalPages(response.totalPages);
            setTotalElements(response.totalElements);
        } catch (err) {
            console.error('Error fetching tariff measures:', err);
            setError('Failed to load tariff measures. Please try again.');
        } finally {
            setLoading(false);
        }
    }, [currentPage, appliedFilters]);

    useEffect(() => {
        fetchTariffMeasures();
    }, [fetchTariffMeasures]);

    // Filter handling functions
    const handleFilterChange = useCallback((key: keyof FilterState, value: string) => {
        setFilters(prev => ({ ...prev, [key]: value }));
        // Apply filters immediately for non-search filters
        if (key !== 'search') {
            setAppliedFilters(prev => ({ ...prev, [key]: value }));
        } else {
            // For search, use debounced value
            setAppliedFilters(prev => ({ ...prev, [key]: value }));
        }
    }, []);

    // Debounce search functionality
    useEffect(() => {
        setIsSearching(true);
        const timer = setTimeout(() => {
            setSearchDebounce(searchTerm);
            setIsSearching(false);
        }, 500); // 500ms delay

        return () => clearTimeout(timer);
    }, [searchTerm]);

    // Update filters when debounced search changes
    useEffect(() => {
        handleFilterChange('search', searchDebounce);
    }, [searchDebounce, handleFilterChange]);

    const hasActiveFilters = Object.values(appliedFilters).some(value => value !== '');

    // Use API hooks to get filter options from dedicated endpoints
    const { data: availableAgreements = [] } = useAgreementNamesQuery();
    const { data: rawRateTypes = [] } = useRateTypeCodesQuery();

    // Process rate types to remove duplicates (0 and 0.0 should be treated as the same)
    const availableRateTypes = useMemo(() => {
        const uniqueRateTypes = new Set<string>();
        const processedTypes: string[] = [];

        rawRateTypes.forEach(rateType => {
            // Convert decimal codes to integers for deduplication (0.0 -> 0, 1.0 -> 1, etc.)
            let normalizedType = rateType;

            // Handle decimal numbers like "0.0", "1.0", "9.0" -> "0", "1", "9"
            if (rateType.match(/^\d+\.0$/)) {
                normalizedType = rateType.split('.')[0];
            }

            // Only add if we haven't seen this normalized type before
            if (!uniqueRateTypes.has(normalizedType)) {
                uniqueRateTypes.add(normalizedType);
                processedTypes.push(normalizedType);
            }
        });

        // Sort the rate types: numbers first (0, 1, 2, ...), then non-numeric (IL, N, T, nan)
        return processedTypes.sort((a, b) => {
            const aIsNum = !isNaN(Number(a));
            const bIsNum = !isNaN(Number(b));

            if (aIsNum && bIsNum) {
                return Number(a) - Number(b);  // Numeric sort
            } else if (aIsNum && !bIsNum) {
                return -1;  // Numbers come first
            } else if (!aIsNum && bIsNum) {
                return 1;   // Letters come after numbers
            } else {
                return a.localeCompare(b);  // Alphabetic sort for non-numeric
            }
        });
    }, [rawRateTypes]);

    // Helper function to get rate type description with code prefix
    const getRateTypeDescription = (rateTypeCode: string): string => {
        const code = parseInt(rateTypeCode, 10).toString();

        // Handle special cases that don't parse to integers
        if (rateTypeCode === 'nan' || rateTypeCode === 'N' || rateTypeCode === 'T' || rateTypeCode === 'IL') {
            return `${rateTypeCode} - Special Rate`;
        }

        // Handle decimal codes like "0.0", "9.0"
        if (rateTypeCode.includes('.')) {
            return `${rateTypeCode} - ${getDescriptionForCode(rateTypeCode.split('.')[0])}`;
        }

        return `${rateTypeCode} - ${getDescriptionForCode(code)}`;
    };

    // Helper function to get description for a rate code
    const getDescriptionForCode = (code: string): string => {
        switch (code) {
            case "0":
                return "Duty-free";
            case "1":
                return "Specific (weight)";
            case "2":
                return "Specific (quantity)";
            case "3":
                return "Dual specific";
            case "4":
                return "Compound (weight + value)";
            case "5":
                return "Compound (quantity + value)";
            case "6":
                return "Complex calculation";
            case "7":
                return "Ad Valorem (percentage)";
            case "9":
                return "Compound rate";
            default:
                return "Custom Rate";
        }
    };

    const clearFilters = () => {
        const emptyFilters = { search: '', agreement: '', countryCode: '', rateType: '' };
        setFilters(emptyFilters);
        setAppliedFilters(emptyFilters);
        setSearchTerm('');
    };

    const handlePageChange = (page: number) => {
        setCurrentPage(page);
    };

    const handleRefresh = () => {
        setCurrentPage(0);
        fetchTariffMeasures();
    };

    if (!mounted) {
        return <div className="min-h-screen bg-gray-50 dark:bg-gray-900" />;
    }

    return (
        <div className={`min-h-screen transition-colors ${isDark ? 'bg-gray-900 text-white' : 'bg-gray-50 text-gray-900'
            }`}>
            {/* Header */}
            <div className={`border-b transition-colors ${isDark ? 'border-gray-700 bg-gray-800' : 'border-gray-200 bg-white'
                }`}>
                <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
                    <div className="flex items-center justify-between h-16">
                        <div className="flex items-center space-x-4">
                            <Link
                                href="/admin"
                                className={`p-2 rounded-lg transition-colors hover:bg-opacity-80 ${isDark ? 'text-gray-300 hover:bg-gray-700' : 'text-gray-600 hover:bg-gray-100'
                                    }`}
                            >
                                <ArrowLeft className="w-5 h-5" />
                            </Link>
                            <div>
                                <h1 className="text-2xl font-bold">Tariff Measures</h1>
                                <p className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-600'}`}>
                                    Manage trade tariff measures and classifications
                                </p>
                            </div>
                        </div>
                        <button
                            onClick={handleRefresh}
                            disabled={loading}
                            className={`flex items-center space-x-2 px-4 py-2 rounded-lg transition-colors ${loading
                                ? 'opacity-50 cursor-not-allowed'
                                : isDark
                                    ? 'bg-cyan-600 hover:bg-cyan-700 text-white'
                                    : 'bg-cyan-500 hover:bg-cyan-600 text-white'
                                }`}
                        >
                            <RefreshCw className={`w-4 h-4 ${loading ? 'animate-spin' : ''}`} />
                            <span>Refresh</span>
                        </button>
                    </div>
                </div>
            </div>

            {/* Main Content */}
            <div className="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8 py-8">
                {/* Search and Filters */}
                <div className={`rounded-lg shadow-sm border p-6 mb-6 ${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'
                    }`}>
                    {/* Search Bar */}
                    <div className="mb-6">
                        <div className="relative">
                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <Search className={`w-5 h-5 ${isDark ? 'text-gray-400' : 'text-gray-500'}`} />
                            </div>
                            <input
                                type="text"
                                placeholder="Search by HTS code, description, or ID..."
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                                className={`w-full pl-10 pr-10 py-3 rounded-lg border transition-colors ${isDark
                                    ? 'bg-gray-700 border-gray-600 text-white placeholder-gray-400 focus:border-cyan-500'
                                    : 'bg-white border-gray-300 text-gray-900 placeholder-gray-500 focus:border-cyan-500'
                                    } focus:outline-none focus:ring-2 focus:ring-cyan-500/20`}
                            />
                            {isSearching && (
                                <div className="absolute inset-y-0 right-0 pr-3 flex items-center">
                                    <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin opacity-50" />
                                </div>
                            )}
                        </div>
                    </div>

                    {/* Filters */}
                    <div className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-4">
                        <div className="md:col-span-4">
                            <div className={`flex items-center gap-2 mb-4 text-sm font-medium ${isDark ? 'text-gray-300' : 'text-gray-700'
                                }`}>
                                <Filter className="w-4 h-4" />
                                <span>Filters</span>
                                {hasActiveFilters && (
                                    <button
                                        onClick={clearFilters}
                                        className="ml-2 text-cyan-500 hover:text-cyan-600 flex items-center gap-1"
                                    >
                                        <X className="w-3 h-3" />
                                        Clear all
                                    </button>
                                )}
                            </div>
                        </div>

                        <div className="grid grid-cols-1 md:grid-cols-3 gap-4 md:col-span-4">
                            {/* Agreement Filter */}
                            <div>
                                <label className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'
                                    }`}>
                                    Agreement
                                </label>
                                <select
                                    value={filters.agreement}
                                    onChange={(e) => handleFilterChange('agreement', e.target.value)}
                                    className={`w-full px-3 py-2 rounded-lg border transition-colors ${isDark
                                        ? 'bg-gray-700 border-gray-600 text-white focus:border-cyan-500'
                                        : 'bg-white border-gray-300 text-gray-900 focus:border-cyan-500'
                                        } focus:outline-none focus:ring-2 focus:ring-cyan-500/20`}
                                >
                                    <option value="">All Agreements</option>
                                    {availableAgreements.map(agreement => (
                                        <option key={agreement} value={agreement}>{agreement}</option>
                                    ))}
                                </select>
                            </div>

                            {/* Country Filter */}
                            <CountrySelect
                                value={filters.countryCode}
                                onChange={(value) => handleFilterChange('countryCode', value)}
                                label="Country"
                                showAllOption={true}
                                allOptionLabel="All Countries"
                                countries="all"
                            />

                            {/* Rate Type Filter */}
                            <div>
                                <label className={`block text-sm font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-700'
                                    }`}>
                                    Rate Type
                                </label>
                                <select
                                    value={filters.rateType}
                                    onChange={(e) => handleFilterChange('rateType', e.target.value)}
                                    className={`w-full px-3 py-2 rounded-lg border transition-colors ${isDark
                                        ? 'bg-gray-700 border-gray-600 text-white focus:border-cyan-500'
                                        : 'bg-white border-gray-300 text-gray-900 focus:border-cyan-500'
                                        } focus:outline-none focus:ring-2 focus:ring-cyan-500/20`}
                                >
                                    <option value="">All Rate Types</option>
                                    {availableRateTypes.map((rateType: string) => (
                                        <option key={rateType} value={rateType}>
                                            {getRateTypeDescription(rateType)}
                                        </option>
                                    ))}
                                </select>
                            </div>
                        </div>
                    </div>

                    {/* Active filter indicators */}
                    {hasActiveFilters && (
                        <div className="flex flex-wrap gap-2">
                            {Object.entries(appliedFilters).map(([key, value]) => {
                                if (!value) return null;
                                return (
                                    <span
                                        key={key}
                                        className={`inline-flex items-center gap-1 px-3 py-1 rounded-full text-xs font-medium ${isDark
                                            ? 'bg-cyan-900/50 text-cyan-200 border border-cyan-700'
                                            : 'bg-cyan-100 text-cyan-800 border border-cyan-200'
                                            }`}
                                    >
                                        {key}: {value}
                                        <button
                                            onClick={() => handleFilterChange(key as keyof FilterState, '')}
                                            className="ml-1 hover:bg-cyan-200 hover:bg-opacity-20 rounded-full"
                                        >
                                            <X className="w-3 h-3" />
                                        </button>
                                    </span>
                                );
                            })}
                        </div>
                    )}
                </div>

                {/* Results */}
                {error ? (
                    <div className={`rounded-lg p-6 border ${isDark ? 'bg-red-900/50 border-red-700 text-red-200' : 'bg-red-50 border-red-200 text-red-800'
                        }`}>
                        <div className="flex items-center space-x-2">
                            <X className="w-5 h-5" />
                            <span>{error}</span>
                        </div>
                    </div>
                ) : (
                    <>
                        {/* Summary */}
                        <div className={`rounded-lg border p-4 mb-6 ${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'
                            }`}>
                            <div className="flex items-center justify-between">
                                <div className={`text-sm ${isDark ? 'text-gray-300' : 'text-gray-600'}`}>
                                    {loading ? (
                                        <div className="flex items-center space-x-2">
                                            <div className="w-4 h-4 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                            <span>Loading tariff measures...</span>
                                        </div>
                                    ) : (
                                        <>
                                            Showing {filteredMeasures.length} of {totalElements} tariff measures
                                            {hasActiveFilters && ` (filtered)`}
                                        </>
                                    )}
                                </div>
                            </div>
                        </div>

                        {/* Table */}
                        <div className={`rounded-lg border overflow-hidden ${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'
                            }`}>
                            <div className="overflow-x-auto">
                                <table className="w-full">
                                    <thead className={`${isDark ? 'bg-gray-700' : 'bg-gray-50'}`}>
                                        <tr>
                                            <th className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? 'text-gray-300' : 'text-gray-500'
                                                }`}>
                                                HTS Code
                                            </th>
                                            <th className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? 'text-gray-300' : 'text-gray-500'
                                                }`}>
                                                Description
                                            </th>
                                            <th className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? 'text-gray-300' : 'text-gray-500'
                                                }`}>
                                                Agreement
                                            </th>
                                            <th className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? 'text-gray-300' : 'text-gray-500'
                                                }`}>
                                                Trade Route
                                            </th>
                                            <th className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? 'text-gray-300' : 'text-gray-500'
                                                }`}>
                                                Rate
                                            </th>
                                        </tr>
                                    </thead>
                                    <tbody className={`divide-y ${isDark ? 'divide-gray-700' : 'divide-gray-200'}`}>
                                        {loading ? (
                                            <tr>
                                                <td colSpan={5} className="px-6 py-12 text-center">
                                                    <div className="flex items-center justify-center space-x-2">
                                                        <div className="w-6 h-6 border-2 border-current border-t-transparent rounded-full animate-spin" />
                                                        <span className={isDark ? 'text-gray-400' : 'text-gray-500'}>
                                                            Loading tariff measures...
                                                        </span>
                                                    </div>
                                                </td>
                                            </tr>
                                        ) : filteredMeasures.length === 0 ? (
                                            <tr>
                                                <td colSpan={5} className="px-6 py-12 text-center">
                                                    <div className={`text-lg font-medium mb-2 ${isDark ? 'text-gray-300' : 'text-gray-900'
                                                        }`}>
                                                        No tariff measures found
                                                    </div>
                                                    <p className={`text-sm ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                        {hasActiveFilters
                                                            ? 'Try adjusting your search criteria or clearing filters.'
                                                            : 'No data available at the moment.'
                                                        }
                                                    </p>
                                                </td>
                                            </tr>
                                        ) : (
                                            filteredMeasures.map((measure) => (
                                                <tr key={measure.id} className={`hover:bg-opacity-50 transition-colors ${isDark ? 'hover:bg-gray-700' : 'hover:bg-gray-50'
                                                    }`}>
                                                    <td className={`px-6 py-4 whitespace-nowrap text-sm font-medium ${isDark ? 'text-cyan-400' : 'text-cyan-600'
                                                        }`}>
                                                        {measure.htsCode.htsCode}
                                                    </td>
                                                    <td className={`px-6 py-4 text-sm ${isDark ? 'text-gray-300' : 'text-gray-900'}`}>
                                                        <div className="max-w-xs truncate">
                                                            {measure.htsCode.briefDescription || 'No description'}
                                                        </div>
                                                    </td>
                                                    <td className={`px-6 py-4 whitespace-nowrap text-sm ${isDark ? 'text-gray-300' : 'text-gray-900'}`}>
                                                        {measure.agreement?.agreement || 'N/A'}
                                                    </td>
                                                    <td className={`px-6 py-4 text-sm ${isDark ? 'text-gray-300' : 'text-gray-900'}`}>
                                                        <div className="flex flex-col space-y-1">
                                                            <span className="text-xs font-medium">
                                                                {measure.agreement?.exportCountry?.name || 'Unknown'} → {measure.agreement?.importCountry?.name || 'Unknown'}
                                                            </span>
                                                            <span className={`text-xs ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                                {measure.agreement?.exportCountry?.iso3} → {measure.agreement?.importCountry?.iso3}
                                                            </span>
                                                        </div>
                                                    </td>
                                                    <td className={`px-6 py-4 whitespace-nowrap text-sm ${isDark ? 'text-gray-300' : 'text-gray-900'}`}>
                                                        <div className="flex flex-col">
                                                            <span className="font-medium">
                                                                {measure.adValRate ? `${measure.adValRate}%` :
                                                                    measure.specificRate ? `${measure.specificRate}` :
                                                                        measure.otherRate ? `${measure.otherRate}` : 'N/A'}
                                                            </span>
                                                            <span className={`text-xs ${isDark ? 'text-gray-400' : 'text-gray-500'}`}>
                                                                Type: {measure.rateTypeCode}
                                                            </span>
                                                        </div>
                                                    </td>
                                                </tr>
                                            ))
                                        )}
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div className={`flex items-center justify-between px-4 py-3 mt-6 rounded-lg border ${isDark ? 'bg-gray-800 border-gray-700' : 'bg-white border-gray-200'
                                }`}>
                                <div className={`text-sm ${isDark ? 'text-gray-300' : 'text-gray-700'}`}>
                                    Page {currentPage + 1} of {totalPages}
                                </div>
                                <div className="flex items-center space-x-2">
                                    <button
                                        onClick={() => handlePageChange(Math.max(0, currentPage - 1))}
                                        disabled={currentPage === 0}
                                        className={`p-2 rounded-lg transition-colors ${currentPage === 0
                                            ? 'opacity-50 cursor-not-allowed'
                                            : isDark
                                                ? 'text-gray-300 hover:bg-gray-700'
                                                : 'text-gray-600 hover:bg-gray-100'
                                            }`}
                                    >
                                        <ChevronLeft className="w-5 h-5" />
                                    </button>
                                    <button
                                        onClick={() => handlePageChange(Math.min(totalPages - 1, currentPage + 1))}
                                        disabled={currentPage >= totalPages - 1}
                                        className={`p-2 rounded-lg transition-colors ${currentPage >= totalPages - 1
                                            ? 'opacity-50 cursor-not-allowed'
                                            : isDark
                                                ? 'text-gray-300 hover:bg-gray-700'
                                                : 'text-gray-600 hover:bg-gray-100'
                                            }`}
                                    >
                                        <ChevronRight className="w-5 h-5" />
                                    </button>
                                </div>
                            </div>
                        )}
                    </>
                )}
            </div>
        </div>
    );
}