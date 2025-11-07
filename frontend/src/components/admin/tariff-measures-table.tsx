"use client";

import React, { useState } from "react";
import { useTheme } from "next-themes";
// TEMPORARY: Clerk disabled for debugging
// import { useUser } from "@clerk/nextjs";
import { useDebounce } from "@uidotdev/usehooks";
import type { TariffMeasure } from "@/lib/api-client";
import {
    useTariffMeasuresQuery,
    useDeleteTariffMeasureMutation,
    usePermanentlyDeleteTariffMeasureMutation,
    useRateTypeCodesQuery,
} from "@/lib/api-hooks";
import {
    Dialog,
    DialogContent,
    DialogDescription,
    DialogFooter,
    DialogHeader,
    DialogTitle,
} from "@/components/ui/dialog";
import {
    DropdownMenu,
    DropdownMenuContent,
    DropdownMenuItem,
    DropdownMenuTrigger,
} from "@/components/ui/dropdown-menu";
import {
    Edit,
    Trash2,
    Plus,
    ChevronLeft,
    ChevronRight,
    Search,
    ChevronDown,
} from "lucide-react";

interface TariffMeasuresTableProps {
    onEdit?: (measure: TariffMeasure) => void;
    onAdd?: () => void;
}

export function TariffMeasuresTable({
    onEdit,
    onAdd,
}: TariffMeasuresTableProps) {
    const [currentPage, setCurrentPage] = useState(0);
    const [pageSize] = useState(10);
    const [showDeleteConfirm, setShowDeleteConfirm] = useState<number | null>(
        null,
    );
    const [deleteMode, setDeleteMode] = useState<"soft" | "permanent">("soft");

    // TEMPORARY: Clerk disabled for debugging
    // const { user } = useUser();
    const user = null; // Stub for testing

    // Search and filter states
    const [searchTerm, setSearchTerm] = useState("");
    const [statusFilter, setStatusFilter] = useState<
        "all" | "active" | "expired"
    >("all");
    const [rateTypeFilter, setRateTypeFilter] = useState("");

    // Debounced search term for API calls
    const debouncedSearchTerm = useDebounce(searchTerm, 300);

    // Theme support
    const { resolvedTheme } = useTheme();
    const isDark = resolvedTheme === "dark";

    // React Query hooks - use filters directly in the query
    const {
        data: response,
        isLoading,
        error,
    } = useTariffMeasuresQuery(currentPage, pageSize, {
        search: debouncedSearchTerm,
        rateType: rateTypeFilter,
    });

    // Rate type codes for the dropdown
    const { data: rateTypeCodes } = useRateTypeCodesQuery();

    // Rate type code descriptions mapping
    const getRateTypeDescription = (code: string): string => {
        // Clean the code (remove .0000 suffixes)
        const cleanCode = code.replace(/\.0+$/, "");

        // Handle numeric rate type codes (0-7) from database
        switch (cleanCode) {
            case "0":
                return "Duty-free product";
            case "1":
                return "Duty based on weight";
            case "2":
                return "Duty based on quantity";
            case "3":
                return "Duty on both measurements";
            case "4":
                return "Compound rate (weight/quantity + value)";
            case "5":
                return "Compound rate (quantity + value)";
            case "6":
                return "Complex duty (all measurements + value)";
            case "7":
                return "Ad Valorem (percentage of value)";
            case "9":
                return "Special rate";
            // Handle letter-based codes
            case "AD":
            case "ADVAL":
                return "Ad Valorem (percentage of value)";
            case "SP":
            case "SPECIFIC":
                return "Specific (fixed amount per unit)";
            case "CP":
            case "COMPOUND":
                return "Compound (ad valorem + specific)";
            case "MX":
            case "MIXED":
                return "Mixed (higher of ad valorem or specific)";
            case "FR":
            case "FREE":
                return "Free (duty-free)";
            case "IL":
                return "In-line rate";
            case "K":
                return "Kilogram rate";
            case "N":
                return "Number rate";
            case "Q":
                return "Quantity rate";
            case "T":
                return "Ton rate";
            case "X":
                return "Special calculation";
            default:
                return "Other rate type";
        }
    };

    // Create unique rate type options for the dropdown
    const rateTypeOptions = !rateTypeCodes
        ? []
        : (() => {
            const seen = new Set<string>();
            return rateTypeCodes
                .map((code) => {
                    const cleanCode = code.replace(/\.0+$/, "");
                    return { original: code, clean: cleanCode };
                })
                .filter(({ clean }) => {
                    if (seen.has(clean.toUpperCase()) || clean === "nan") return false;
                    seen.add(clean.toUpperCase());
                    return true;
                })
                .sort((a, b) => a.clean.localeCompare(b.clean));
        })();

    const deleteMutation = useDeleteTariffMeasureMutation({
        onSuccess: () => {
            setShowDeleteConfirm(null);
        },
        onError: (error) => {
            console.error("Failed to delete tariff measure:", error);
            alert("Failed to delete tariff measure");
        },
    });

    const permanentDeleteMutation = usePermanentlyDeleteTariffMeasureMutation({
        onSuccess: () => {
            setShowDeleteConfirm(null);
        },
        onError: (error) => {
            console.error("Failed to permanently delete tariff measure:", error);
            alert("Failed to permanently delete tariff measure");
        },
    });

    const measures = response?.content || [];

    const totalPages = response?.totalPages || 0;

    // Wrapper functions that reset pagination when filters change
    const updateSearchTerm = (value: string) => {
        setSearchTerm(value);
        setCurrentPage(0);
    };

    const updateStatusFilter = (value: "all" | "active" | "expired") => {
        setStatusFilter(value);
        setCurrentPage(0);
    };

    const updateRateTypeFilter = (value: string) => {
        setRateTypeFilter(value);
        setCurrentPage(0);
    };

    // Apply client-side status filter only (since backend doesn't handle this)
    const filteredMeasures =
        statusFilter === "all"
            ? measures
            : measures.filter((measure) => {
                const isActive = !measure.effectiveTo;
                return statusFilter === "active" ? isActive : !isActive;
            });

    const handleDelete = (id: number) => {
        if (deleteMode === "permanent") {
            permanentDeleteMutation.mutate(id);
        } else {
            deleteMutation.mutate(id);
        }
    };

    const getUserIdentifier = () => {
        return (
            user?.username ||
            user?.firstName ||
            user?.emailAddresses?.[0]?.emailAddress ||
            user?.id ||
            "unknown-user"
        );
    };

    const canPermanentlyDelete = (measure: TariffMeasure) => {
        if (!measure.createdBy || !user) return false;
        const currentUserIdentifier = getUserIdentifier();
        return measure.createdBy === currentUserIdentifier;
    };

    const openDeleteConfirm = (id: number, measure: TariffMeasure) => {
        setShowDeleteConfirm(id);
        setDeleteMode(canPermanentlyDelete(measure) ? "soft" : "soft"); // Default to soft delete
    };

    const formatDate = (dateString: string) => {
        return new Date(dateString).toLocaleDateString();
    };

    const formatRate = (rate?: number) => {
        return rate ? `${rate.toFixed(4)}%` : "N/A";
    };

    return (
        <div
            className={`shadow rounded-lg ${isDark ? "bg-gray-800 border-gray-700" : "bg-white border-gray-200"}`}
        >
            <div
                className={`px-6 py-4 border-b ${isDark ? "border-gray-700" : "border-gray-200"}`}
            >
                <div className="flex items-center justify-between mb-4">
                    <div>
                        <h3
                            className={`text-lg font-medium ${isDark ? "text-white" : "text-gray-900"}`}
                        >
                            Tariff Measures
                        </h3>
                        <p
                            className={`mt-1 text-sm ${isDark ? "text-gray-400" : "text-gray-500"}`}
                        >
                            Manage tariff rates and measures for different HTS codes and trade
                            agreements
                        </p>
                    </div>
                    <button
                        type="button"
                        onClick={onAdd}
                        className="inline-flex items-center px-3 py-2 border border-transparent text-sm leading-4 font-medium rounded-md text-white bg-cyan-600 hover:bg-cyan-700 focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500"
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
                                onChange={(e) => updateSearchTerm(e.target.value)}
                                className={`block w-full pl-10 pr-3 py-2 border rounded-md leading-5 placeholder-gray-500 focus:outline-none focus:placeholder-gray-400 focus:ring-1 focus:ring-cyan-500 focus:border-cyan-500 text-sm transition-colors ${isDark
                                        ? "bg-gray-700 border-gray-600 text-white placeholder-gray-400"
                                        : "bg-white border-gray-300 text-gray-900 placeholder-gray-500"
                                    }`}
                            />
                        </div>
                    </div>

                    {/* Status Filter */}
                    <div className="sm:w-40">
                        <DropdownMenu>
                            <DropdownMenuTrigger asChild>
                                <button
                                    type="button"
                                    className={`inline-flex items-center justify-between w-full px-3 py-2 border rounded-md leading-5 focus:outline-none focus:ring-1 focus:ring-cyan-500 focus:border-cyan-500 text-sm transition-colors ${isDark
                                            ? "bg-gray-700 border-gray-600 text-white hover:bg-gray-600"
                                            : "bg-white border-gray-300 text-gray-900 hover:bg-gray-50"
                                        }`}
                                >
                                    <span>
                                        {statusFilter === "all"
                                            ? "All Status"
                                            : statusFilter === "active"
                                                ? "Active"
                                                : "Expired"}
                                    </span>
                                    <ChevronDown className="h-4 w-4 ml-1" />
                                </button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent align="start" className="w-40">
                                <DropdownMenuItem
                                    onClick={() => updateStatusFilter("all")}
                                    className={
                                        statusFilter === "all"
                                            ? "bg-cyan-50 dark:bg-cyan-900/20"
                                            : ""
                                    }
                                >
                                    All Status
                                </DropdownMenuItem>
                                <DropdownMenuItem
                                    onClick={() => updateStatusFilter("active")}
                                    className={
                                        statusFilter === "active"
                                            ? "bg-cyan-50 dark:bg-cyan-900/20"
                                            : ""
                                    }
                                >
                                    Active
                                </DropdownMenuItem>
                                <DropdownMenuItem
                                    onClick={() => updateStatusFilter("expired")}
                                    className={
                                        statusFilter === "expired"
                                            ? "bg-cyan-50 dark:bg-cyan-900/20"
                                            : ""
                                    }
                                >
                                    Expired
                                </DropdownMenuItem>
                            </DropdownMenuContent>
                        </DropdownMenu>
                    </div>

                    {/* Rate Type Filter */}
                    <div className="sm:w-60">
                        <DropdownMenu>
                            <DropdownMenuTrigger asChild>
                                <button
                                    type="button"
                                    className={`inline-flex items-center justify-between w-full px-3 py-2 border rounded-md leading-5 focus:outline-none focus:ring-1 focus:ring-cyan-500 focus:border-cyan-500 text-sm transition-colors ${isDark
                                            ? "bg-gray-700 border-gray-600 text-white hover:bg-gray-600"
                                            : "bg-white border-gray-300 text-gray-900 hover:bg-gray-50"
                                        }`}
                                >
                                    <div className="flex items-center justify-between w-full min-w-0 text-left">
                                        <div className="flex items-center min-w-0 flex-1">
                                            <span className="truncate">
                                                {rateTypeFilter
                                                    ? rateTypeFilter.replace(/\.0+$/, "")
                                                    : "All Rate Types"}
                                            </span>
                                            {rateTypeFilter && (
                                                <span className="text-xs text-muted-foreground ml-2 flex-shrink-0">
                                                    {getRateTypeDescription(rateTypeFilter)}
                                                </span>
                                            )}
                                        </div>
                                        <ChevronDown className="h-4 w-4 ml-2 flex-shrink-0" />
                                    </div>
                                </button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent align="start" className="w-80">
                                <DropdownMenuItem
                                    onClick={() => updateRateTypeFilter("")}
                                    className={
                                        !rateTypeFilter ? "bg-cyan-50 dark:bg-cyan-900/20" : ""
                                    }
                                >
                                    <div className="flex items-center justify-between w-full">
                                        <span className="font-medium">All Rate Types</span>
                                    </div>
                                </DropdownMenuItem>
                                {rateTypeOptions.map(({ original, clean }) => (
                                    <DropdownMenuItem
                                        key={original}
                                        onClick={() => updateRateTypeFilter(original)}
                                        className={
                                            rateTypeFilter === original
                                                ? "bg-cyan-50 dark:bg-cyan-900/20"
                                                : ""
                                        }
                                    >
                                        <div className="flex items-center justify-between w-full min-w-0">
                                            <span className="font-medium truncate">{clean}</span>
                                            <span className="text-xs text-muted-foreground ml-2 flex-shrink-0">
                                                {getRateTypeDescription(original)}
                                            </span>
                                        </div>
                                    </DropdownMenuItem>
                                ))}
                            </DropdownMenuContent>
                        </DropdownMenu>
                    </div>

                    {/* Filter Reset */}
                    {(searchTerm || statusFilter !== "all" || rateTypeFilter) && (
                        <button
                            type="button"
                            onClick={() => {
                                setSearchTerm("");
                                setStatusFilter("all");
                                setRateTypeFilter("");
                                setCurrentPage(0);
                            }}
                            className="px-3 py-2 text-sm text-gray-500 hover:text-gray-700 dark:text-gray-400 dark:hover:text-gray-300"
                        >
                            Clear filters
                        </button>
                    )}
                </div>
            </div>

            <div className="px-6 py-4">
                {isLoading ? (
                    <div className="flex justify-center py-8">
                        <div className="text-gray-500">Loading...</div>
                    </div>
                ) : error ? (
                    <div className="flex justify-center py-8">
                        <div className="text-red-500">Error loading data</div>
                    </div>
                ) : (
                    <>
                        <div
                            className={`overflow-x-auto shadow ring-opacity-5 rounded-lg ${isDark ? "bg-gray-800" : "bg-white"}`}
                        >
                            <table
                                className={`min-w-full divide-y ${isDark ? "divide-gray-700" : "divide-gray-300"}`}
                            >
                                <thead className={`${isDark ? "bg-gray-700" : "bg-gray-50"}`}>
                                    <tr>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            HTS Code
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Agreement
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Rate Type
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Ad Val Rate
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Specific Rate
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Status
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Effective Period
                                        </th>
                                        <th
                                            className={`px-6 py-3 text-left text-xs font-medium uppercase tracking-wider ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                        >
                                            Actions
                                        </th>
                                    </tr>
                                </thead>
                                <tbody
                                    className={`divide-y ${isDark ? "bg-gray-800 divide-gray-700" : "bg-white divide-gray-200"}`}
                                >
                                    {measures.length === 0 ? (
                                        <tr>
                                            <td
                                                colSpan={8}
                                                className={`px-6 py-8 text-center ${isDark ? "text-gray-400" : "text-gray-500"}`}
                                            >
                                                No tariff measures found
                                            </td>
                                        </tr>
                                    ) : (
                                        filteredMeasures.map((measure) => (
                                            <tr
                                                key={measure.id}
                                                className={`transition-colors ${isDark ? "hover:bg-gray-700" : "hover:bg-gray-50"}`}
                                            >
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    <div>
                                                        <div
                                                            className={`text-sm font-mono ${isDark ? "text-white" : "text-gray-900"}`}
                                                        >
                                                            {measure.htsCode?.htsCode || "N/A"}
                                                        </div>
                                                        {measure.htsCode?.briefDescription && (
                                                            <div
                                                                className={`text-xs mt-1 ${isDark ? "text-gray-400" : "text-gray-500"}`}
                                                            >
                                                                {measure.htsCode.briefDescription.slice(0, 50)}
                                                                ...
                                                            </div>
                                                        )}
                                                    </div>
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    {measure.agreement ? (
                                                        <div>
                                                            <div
                                                                className={`text-sm font-medium ${isDark ? "text-white" : "text-gray-900"}`}
                                                            >
                                                                {measure.agreement.agreement}
                                                            </div>
                                                            <div className="text-xs text-gray-500 dark:text-gray-400">
                                                                {measure.agreement.exportCountry?.iso3} →{" "}
                                                                {measure.agreement.importCountry?.iso3}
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
                                                <td
                                                    className={`px-6 py-4 whitespace-nowrap text-sm ${isDark ? "text-white" : "text-gray-900"}`}
                                                >
                                                    {formatRate(measure.adValRate)}
                                                </td>
                                                <td
                                                    className={`px-6 py-4 whitespace-nowrap text-sm ${isDark ? "text-white" : "text-gray-900"}`}
                                                >
                                                    {measure.specificRate || "N/A"}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap">
                                                    <span
                                                        className={`inline-flex px-2 py-1 text-xs font-semibold rounded-full ${measure.effectiveTo
                                                                ? "bg-gray-100 text-gray-800 dark:bg-gray-700 dark:text-gray-300"
                                                                : "bg-green-100 text-white dark:bg-green-600 dark:text-green-200"
                                                            }`}
                                                    >
                                                        {measure.effectiveTo ? "Expired" : "Active"}
                                                    </span>
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-xs text-gray-500 dark:text-gray-400">
                                                    <div>From: {formatDate(measure.effectiveFrom)}</div>
                                                    {measure.effectiveTo && (
                                                        <div>To: {formatDate(measure.effectiveTo)}</div>
                                                    )}
                                                </td>
                                                <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                                                    <div className="flex items-center justify-end gap-2">
                                                        <button
                                                            type="button"
                                                            onClick={() => onEdit?.(measure)}
                                                            className="text-cyan-600 hover:text-cyan-900 dark:text-cyan-400 dark:hover:text-cyan-300"
                                                        >
                                                            <Edit className="h-4 w-4" />
                                                        </button>
                                                        <button
                                                            type="button"
                                                            onClick={() =>
                                                                openDeleteConfirm(measure.id || 0, measure)
                                                            }
                                                            disabled={
                                                                deleteMutation.isPending ||
                                                                permanentDeleteMutation.isPending
                                                            }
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
                                <p
                                    className={`text-sm ${isDark ? "text-gray-300" : "text-gray-500"}`}
                                >
                                    Page {currentPage + 1} of {totalPages}
                                </p>
                                <div className="flex items-center gap-2">
                                    <button
                                        type="button"
                                        onClick={() => setCurrentPage(currentPage - 1)}
                                        disabled={currentPage === 0 || isLoading}
                                        className={`inline-flex items-center px-3 py-2 border text-sm leading-4 font-medium rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 disabled:opacity-50 disabled:cursor-not-allowed transition-colors ${isDark
                                                ? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
                                                : "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
                                            }`}
                                    >
                                        <ChevronLeft className="h-4 w-4" />
                                        Previous
                                    </button>
                                    <button
                                        type="button"
                                        onClick={() => setCurrentPage(currentPage + 1)}
                                        disabled={currentPage >= totalPages - 1 || isLoading}
                                        className={`inline-flex items-center px-3 py-2 border text-sm leading-4 font-medium rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 disabled:opacity-50 disabled:cursor-not-allowed transition-colors ${isDark
                                                ? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
                                                : "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
                                            }`}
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

            {/* Delete Confirmation Dialog */}
            <Dialog
                open={!!showDeleteConfirm}
                onOpenChange={() => setShowDeleteConfirm(null)}
            >
                <DialogContent>
                    <DialogHeader>
                        <DialogTitle>Delete Tariff Measure</DialogTitle>
                        <DialogDescription>
                            Choose how you want to delete this tariff measure:
                        </DialogDescription>
                    </DialogHeader>

                    {(() => {
                        const measure = measures.find((m) => m.id === showDeleteConfirm);
                        const canPermDelete = measure && canPermanentlyDelete(measure);

                        return (
                            <div className="space-y-4">
                                {/* Delete Mode Selection */}
                                <div className="space-y-3">
                                    <label className="flex items-start gap-3">
                                        <input
                                            type="radio"
                                            name="deleteMode"
                                            value="soft"
                                            checked={deleteMode === "soft"}
                                            onChange={(e) => setDeleteMode(e.target.value as "soft")}
                                            className="mt-1"
                                        />
                                        <div>
                                            <div
                                                className={`font-medium ${isDark ? "text-gray-300" : "text-gray-700"}`}
                                            >
                                                Deactivate (Recommended)
                                            </div>
                                            <div className="text-xs">
                                                Mark as expired while preserving the record for audit
                                                purposes
                                            </div>
                                        </div>
                                    </label>

                                    {canPermDelete && (
                                        <label className="flex items-start gap-3">
                                            <input
                                                type="radio"
                                                name="deleteMode"
                                                value="permanent"
                                                checked={deleteMode === "permanent"}
                                                onChange={(e) =>
                                                    setDeleteMode(e.target.value as "permanent")
                                                }
                                                className="mt-1"
                                            />
                                            <div>
                                                <div
                                                    className={`font-medium ${isDark ? "text-gray-300" : "text-gray-700"}`}
                                                >
                                                    Permanently Delete
                                                </div>
                                                <div className="text-xs text-red-500">
                                                    Remove completely from database (cannot be undone)
                                                </div>
                                            </div>
                                        </label>
                                    )}
                                </div>
                            </div>
                        );
                    })()}

                    <DialogFooter>
                        <button
                            type="button"
                            onClick={() => setShowDeleteConfirm(null)}
                            className={`px-4 py-2 text-sm font-medium border rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors ${isDark
                                    ? "bg-gray-700 text-white border-gray-600 hover:bg-gray-600"
                                    : "bg-white text-gray-700 border-gray-300 hover:bg-gray-50"
                                }`}
                        >
                            Cancel
                        </button>
                        <button
                            type="button"
                            onClick={() =>
                                showDeleteConfirm && handleDelete(showDeleteConfirm)
                            }
                            className={`px-4 py-2 text-sm font-medium text-white border border-transparent rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 transition-colors ${deleteMode === "permanent"
                                    ? "bg-red-700 hover:bg-red-800 focus:ring-red-500"
                                    : "bg-red-600 hover:bg-red-700 focus:ring-red-500"
                                }`}
                        >
                            {deleteMode === "permanent" ? "Permanently Delete" : "Deactivate"}
                        </button>
                    </DialogFooter>
                </DialogContent>
            </Dialog>
        </div>
    );
}
