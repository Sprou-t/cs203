'use client'

import React, { useState, useEffect } from 'react'
import { useAuthorizedApi } from '@/lib/use-authorized-api'
import { TariffMeasure } from '@/lib/api-client'
import { Edit, Trash2, Plus, ChevronLeft, ChevronRight, Search } from 'lucide-react'

interface TariffMeasuresTableProps {
    onEdit?: (measure: TariffMeasure) => void
    onAdd?: () => void
}

export function TariffMeasuresTable({ onEdit, onAdd }: TariffMeasuresTableProps) {
    const [measures, setMeasures] = useState<TariffMeasure[]>([])
    const [filteredMeasures, setFilteredMeasures] = useState<TariffMeasure[]>([])
    const [loading, setLoading] = useState(false)
    const [currentPage, setCurrentPage] = useState(0)
    const [totalPages, setTotalPages] = useState(0)
    const [pageSize] = useState(10)
    const [deletingId, setDeletingId] = useState<number | null>(null)
    const [showDeleteConfirm, setShowDeleteConfirm] = useState<number | null>(null)

    // Search and filter states
    const [searchTerm, setSearchTerm] = useState('')
    const [statusFilter, setStatusFilter] = useState<'all' | 'active' | 'expired'>('all')
    const [rateTypeFilter, setRateTypeFilter] = useState('')

    const api = useAuthorizedApi()

    const loadMeasures = React.useCallback(async (page: number = 0) => {
        setLoading(true)
        try {
            const response = await api.getTariffMeasures(page, pageSize)
            setMeasures(response.content)
            setTotalPages(response.totalPages)
            setCurrentPage(page)
        } catch (error) {
            console.error('Failed to load tariff measures:', error)
            alert('Failed to load tariff measures')
        } finally {
            setLoading(false)
        }
    }, [api, pageSize])

    // Filter measures based on search term and filters
    React.useEffect(() => {
        let filtered = [...measures]

        // Apply search filter
        if (searchTerm) {
            filtered = filtered.filter(measure =>
                measure.htsCode?.htsCode?.toLowerCase().includes(searchTerm.toLowerCase()) ||
                measure.htsCode?.briefDescription?.toLowerCase().includes(searchTerm.toLowerCase()) ||
                measure.agreement?.agreementName?.toLowerCase().includes(searchTerm.toLowerCase()) ||
                measure.rateTypeCode?.toLowerCase().includes(searchTerm.toLowerCase())
            )
        }

        // Apply status filter
        if (statusFilter !== 'all') {
            filtered = filtered.filter(measure => {
                const isActive = !measure.effectiveTo
                return statusFilter === 'active' ? isActive : !isActive
            })
        }

        // Apply rate type filter
        if (rateTypeFilter) {
            filtered = filtered.filter(measure =>
                measure.rateTypeCode === rateTypeFilter
            )
        }

        setFilteredMeasures(filtered)
    }, [measures, searchTerm, statusFilter, rateTypeFilter])

    useEffect(() => {
        loadMeasures()
    }, [loadMeasures])

    const handleDelete = async (id: number) => {
        setDeletingId(id)
        try {
            await api.deleteTariffMeasure(id)
            alert('Tariff measure deleted successfully')
            await loadMeasures(currentPage)
        } catch (error) {
            console.error('Failed to delete tariff measure:', error)
            alert('Failed to delete tariff measure')
        } finally {
            setDeletingId(null)
            setShowDeleteConfirm(null)
        }
    }

    const formatDate = (dateString: string) => {
        return new Date(dateString).toLocaleDateString()
    }

    const formatRate = (rate?: number) => {
        return rate ? `${rate.toFixed(4)}%` : 'N/A'
    }

    return (
        <div className="bg-white dark:bg-gray-800 shadow rounded-lg">
            <div className="px-6 py-4 border-b border-gray-200 dark:border-gray-700">
                <div className="flex items-center justify-between mb-4">
                    <div>
                        <h3 className="text-lg font-medium text-gray-900 dark:text-white">
                            Tariff Measures
                        </h3>
                        <p className="mt-1 text-sm text-gray-500 dark:text-gray-400">
                            Manage tariff rates and measures for different HTS codes and trade agreements
                        </p>
                    </div>
                    <button
                        onClick={onAdd}
                        className="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-blue-600 hover:bg-blue-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500"
                    >
                        <Plus className="h-4 w-4 mr-2" />
                        Add New
                    </button>
                </div>

                {/* Search and Filter Controls */}
                <div className="flex flex-col sm:flex-row gap-4 mb-4">
                    {/* Search Input */}
                    <div className="flex-1">
                        <div className="relative">
                            <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none">
                                <Search className="h-5 w-5 text-gray-400" />
                            </div>
                            <input
                                type="text"
                                placeholder="Search HTS codes, descriptions, agreements..."
                                value={searchTerm}
                                onChange={(e) => setSearchTerm(e.target.value)}
                                className="block w-full pl-10 pr-3 py-2 border border-gray-300 rounded-md leading-5 bg-white dark:bg-gray-700 placeholder-gray-500 dark:placeholder-gray-400 focus:outline-none focus:placeholder-gray-400 focus:ring-1 focus:ring-blue-500 focus:border-blue-500 dark:border-gray-600 text-sm"
                            />
                        </div>
                    </div>

                    {/* Status Filter */}
                    <div className="sm:w-40">
                        <select
                            value={statusFilter}
                            onChange={(e) => setStatusFilter(e.target.value as 'all' | 'active' | 'expired')}
                            className="block w-full px-3 py-2 border border-gray-300 rounded-md leading-5 bg-white dark:bg-gray-700 focus:outline-none focus:ring-1 focus:ring-blue-500 focus:border-blue-500 dark:border-gray-600 text-sm"
                        >
                            <option value="all">All Status</option>
                            <option value="active">Active</option>
                            <option value="expired">Expired</option>
                        </select>
                    </div>

                    {/* Rate Type Filter */}
                    <div className="sm:w-40">
                        <select
                            value={rateTypeFilter}
                            onChange={(e) => setRateTypeFilter(e.target.value)}
                            className="block w-full px-3 py-2 border border-gray-300 rounded-md leading-5 bg-white dark:bg-gray-700 focus:outline-none focus:ring-1 focus:ring-blue-500 focus:border-blue-500 dark:border-gray-600 text-sm"
                        >
                            <option value="">All Rate Types</option>
                            <option value="ADVAL">Ad Valorem</option>
                            <option value="SPECIFIC">Specific</option>
                            <option value="COMPOUND">Compound</option>
                            <option value="MIXED">Mixed</option>
                        </select>
                    </div>

                    {/* Filter Reset */}
                    {(searchTerm || statusFilter !== 'all' || rateTypeFilter) && (
                        <button
                            onClick={() => {
                                setSearchTerm('')
                                setStatusFilter('all')
                                setRateTypeFilter('')
                            }}
                            className="px-3 py-2 text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300"
                        >
                            Clear filters
                        </button>
                    )}
                </div>
            </div>

            <div className="px-6 py-4">
                {loading ? (
                    <div className="flex justify-center py-8">
                        <div className="text-gray-500">Loading...</div>
                    </div>
                ) : (
                    <>
                        <div className="overflow-hidden shadow ring-1 ring-black ring-opacity-5 rounded-lg">
                            <table className="min-w-full divide-y divide-gray-300 dark:divide-gray-700">
                                <thead className="bg-gray-50 dark:bg-gray-700">
                                    <tr>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            HTS Code
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Agreement
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Rate Type
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Ad Val Rate
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Specific Rate
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Status
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Effective Period
                                        </th>
                                        <th className="px-6 py-3 text-left text-xs font-medium text-gray-500 dark:text-gray-300 uppercase tracking-wider">
                                            Actions
                                        </th>
                                    </tr>
                                </thead>
                                <tbody className="bg-white dark:bg-gray-800 divide-y divide-gray-200 dark:divide-gray-700">
                                    {measures.length === 0 ? (
                                        <tr>
                                            <td colSpan={8} className="px-6 py-8 text-center text-gray-500 dark:text-gray-400">
                                                No tariff measures found
                                            </td>
                                        </tr>
                                    ) : (
                                        filteredMeasures.map((measure) => (
                                            <tr key={measure.id} className="hover:bg-gray-50 dark:hover:bg-gray-700">
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    <div>
                                                        <div className="text-sm font-mono text-gray-900 dark:text-white">
                                                            {measure.htsCode?.htsCode || 'N/A'}
                                                        </div>
                                                        {measure.htsCode?.briefDescription && (
                                                            <div className="text-xs text-gray-500 dark:text-gray-400 mt-1">
                                                                {measure.htsCode.briefDescription.slice(0, 50)}...
                                                            </div>
                                                        )}
                                                    </div>
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    {measure.agreement ? (
                                                        <div>
                                                            <div className="text-sm font-medium text-gray-900 dark:text-white">
                                                                {measure.agreement.agreementName}
                                                            </div>
                                                            <div className="text-xs text-gray-500 dark:text-gray-400">
                                                                {measure.agreement.exportIso3} → {measure.agreement.importIso3}
                                                            </div>
                                                        </div>
                                                    ) : (
                                                        <span className="text-gray-500">N/A</span>
                                                    )}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    {measure.rateTypeCode && (
                                                        <span className="inline-flex px-2 py-1 text-xs font-semibold rounded-full bg-blue-100 text-blue-800 dark:bg-blue-900 dark:text-blue-200">
                                                            {measure.rateTypeCode}
                                                        </span>
                                                    )}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-white">
                                                    {formatRate(measure.adValRate)}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-sm text-gray-900 dark:text-white">
                                                    {measure.specificRate || 'N/A'}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    <span className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${measure.effectiveTo
                                                            ? 'bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300'
                                                            : 'bg-green-100 text-green-800 dark:bg-green-900 dark:text-green-200'
                                                        }`}>
                                                        {measure.effectiveTo ? 'Expired' : 'Active'}
                                                    </span>
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-500 dark:text-gray-400">
                                                    <div>From: {formatDate(measure.effectiveFrom)}</div>
                                                    {measure.effectiveTo && (
                                                        <div>To: {formatDate(measure.effectiveTo)}</div>
                                                    )}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                                    <div className="flex items-center gap-2">
                                                        <button
                                                            onClick={() => onEdit?.(measure)}
                                                            className="text-blue-600 hover:text-blue-900 dark:text-blue-400 dark:hover:text-blue-300"
                                                        >
                                                            <Edit className="h-4 w-4" />
                                                        </button>
                                                        <button
                                                            onClick={() => setShowDeleteConfirm(measure.id || 0)}
                                                            disabled={deletingId === measure.id}
                                                            className="text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300 disabled:opacity-50"
                                                        >
                                                            <Trash2 className="h-4 w-4" />
                                                        </button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>

                        {/* Pagination */}
                        {totalPages > 1 && (
                            <div className="flex items-center justify-between pt-4">
                                <p className="text-sm text-gray-500">
                                    Page {currentPage + 1} of {totalPages}
                                </p>
                                <div className="flex items-center gap-2">
                                    <button
                                        onClick={() => loadMeasures(currentPage - 1)}
                                        disabled={currentPage === 0 || loading}
                                        className="inline-flex items-center px-3 py-2 border border-gray-300 text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed dark:bg-gray-700 dark:text-white dark:border-gray-600 dark:hover:bg-gray-600"
                                    >
                                        <ChevronLeft className="h-4 w-4" />
                                        Previous
                                    </button>
                                    <button
                                        onClick={() => loadMeasures(currentPage + 1)}
                                        disabled={currentPage >= totalPages - 1 || loading}
                                        className="inline-flex items-center px-3 py-2 border border-gray-300 text-sm leading-4 font-medium rounded-md text-gray-700 bg-white hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 disabled:opacity-50 disabled:cursor-not-allowed dark:bg-gray-700 dark:text-white dark:border-gray-600 dark:hover:bg-gray-600"
                                    >
                                        Next
                                        <ChevronRight className="h-4 w-4" />
                                    </button>
                                </div>
                            </div>
                        )}
                    </>
                )}
            </div>

            {/* Delete Confirmation Modal */}
            {showDeleteConfirm && (
                <div className="fixed inset-0 bg-black bg-opacity-50 flex items-center justify-center z-50">
                    <div className="bg-white dark:bg-gray-800 rounded-lg p-6 max-w-md w-full mx-4">
                        <h3 className="text-lg font-medium text-gray-900 dark:text-white mb-4">
                            Delete Tariff Measure
                        </h3>
                        <p className="text-sm text-gray-500 dark:text-gray-400 mb-6">
                            Are you sure you want to delete this tariff measure?
                            This action cannot be undone and will create a new temporal version.
                        </p>
                        <div className="flex justify-end gap-3">
                            <button
                                onClick={() => setShowDeleteConfirm(null)}
                                className="px-4 py-2 text-sm font-medium text-gray-700 bg-white border border-gray-300 rounded-md hover:bg-gray-50 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-blue-500 dark:bg-gray-700 dark:text-white dark:border-gray-600 dark:hover:bg-gray-600"
                            >
                                Cancel
                            </button>
                            <button
                                onClick={() => handleDelete(showDeleteConfirm)}
                                className="px-4 py-2 text-sm font-medium text-white bg-red-600 border border-transparent rounded-md hover:bg-red-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500"
                            >
                                Delete
                            </button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    )
}