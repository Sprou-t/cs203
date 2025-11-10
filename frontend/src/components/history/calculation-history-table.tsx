"use client";

import React, { useState } from "react";
import { useRouter } from "next/navigation";
import {
  useSavedCalculationsQuery,
  useDeleteCalculationMutation,
  useSavedCalculationQuery,
  useUpdateCalculationMutation,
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
  Eye,
  Trash2,
  Calculator,
  DollarSign,
  Globe,
  Ship,
  Calendar,
  ChevronLeft,
  ChevronRight,
  ChevronDown,
  ChevronUp,
  Loader2,
  Pencil,
} from "lucide-react";
import type { CalculationSummary } from "@/lib/api-client";
import { EditCalculationDialog } from "./edit-calculation-dialog";

export function CalculationHistoryTable() {
  const router = useRouter();
  const [currentPage, setCurrentPage] = useState(0);
  const [pageSize] = useState(10);
  const [showDeleteConfirm, setShowDeleteConfirm] = useState<number | null>(
    null
  );
  const [expandedRow, setExpandedRow] = useState<number | null>(null);
  const [editingCalculationId, setEditingCalculationId] = useState<
    number | null
  >(null);

  // React Query hooks
  const {
    data: pageResponse,
    isLoading,
    error,
  } = useSavedCalculationsQuery(currentPage, pageSize);
  const calculations = pageResponse?.content || [];
  const totalPages = pageResponse?.totalPages || 0;
  const totalElements = pageResponse?.totalElements || 0;

  const deleteMutation = useDeleteCalculationMutation({
    onSuccess: () => {
      setShowDeleteConfirm(null);
    },
    onError: (error) => {
      console.error("Failed to delete calculation:", error);
      alert("Failed to delete calculation");
    },
  });

  const updateMutation = useUpdateCalculationMutation({
    onSuccess: () => {
      setEditingCalculationId(null);
    },
    onError: (error) => {
      console.error("Failed to update calculation:", error);
      alert("Failed to update calculation");
    },
  });

  const handleDelete = (id: number) => {
    deleteMutation.mutate(id);
  };

  const handleEdit = (id: number) => {
    setEditingCalculationId(id);
  };

  const handleSaveEdit = (name: string, notes: string) => {
    if (editingCalculationId) {
      updateMutation.mutate({
        id: editingCalculationId,
        data: {
          calculationName: name,
          notes: notes || undefined,
        },
      });
    }
  };

  const handleView = (id: number) => {
    router.push(`/history/${id}`);
  };

  const formatMoney = (value?: number | null) => {
    if (value == null) return "—";
    return new Intl.NumberFormat(undefined, {
      style: "currency",
      currency: "USD",
    }).format(value);
  };

  const formatDate = (dateString?: string | null) => {
    if (!dateString) return "—";
    return new Intl.DateTimeFormat(undefined, {
      year: "numeric",
      month: "short",
      day: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    }).format(new Date(dateString));
  };

  const toggleExpand = (id: number) => {
    setExpandedRow(expandedRow === id ? null : id);
  };

  // Component for expanded row details
  const ExpandedRowDetails = ({ calculationId }: { calculationId: number }) => {
    const { data: calculation, isLoading } =
      useSavedCalculationQuery(calculationId);

    if (isLoading) {
      return (
        <tr>
          <td
            colSpan={6}
            className="px-6 py-4 bg-gray-50 dark:bg-gray-900"
          >
            <div className="flex justify-center">
              <div
                className="text-sm text-gray-500 dark:text-gray-400"
              >
                Loading details...
              </div>
            </div>
          </td>
        </tr>
      );
    }

    if (!calculation) {
      return null;
    }

    return (
      <tr>
        <td
          colSpan={6}
          className="px-6 py-4 bg-gray-50 dark:bg-gray-900"
        >
          <div className="space-y-4">
            {/* Input Parameters */}
            {calculation.inputParams && (
              <div>
                <h4
                  className="text-sm font-semibold mb-2 text-gray-900 dark:text-white"
                >
                  Input Parameters
                </h4>
                <div className="grid grid-cols-2 md:grid-cols-4 gap-3">
                  <div
                    className="text-xs text-gray-600 dark:text-gray-400"
                  >
                    <span className="font-medium">Quantity:</span>{" "}
                    {calculation.inputParams.quantity.toLocaleString()}
                  </div>
                  <div
                    className="text-xs text-gray-600 dark:text-gray-400"
                  >
                    <span className="font-medium">Goods Value:</span>{" "}
                    {formatMoney(calculation.inputParams.goodsValue)}
                  </div>
                  <div
                    className="text-xs text-gray-600 dark:text-gray-400"
                  >
                    <span className="font-medium">Weight:</span>{" "}
                    {calculation.inputParams.weightKg.toFixed(2)} kg
                  </div>
                  <div
                    className="text-xs text-gray-600 dark:text-gray-400"
                  >
                    <span className="font-medium">Volume:</span>{" "}
                    {calculation.inputParams.volumeCubicMeters.toFixed(2)} m³
                  </div>
                </div>
              </div>
            )}

            {/* Scenarios Summary */}
            <div>
              <h4
                className="text-sm font-semibold mb-2 text-gray-900 dark:text-white"
              >
                Scenarios (sorted by cost: lowest to highest)
              </h4>
              <div className="space-y-2">
                {[...calculation.scenarios]
                  .sort((a, b) => {
                    const aTotal = a.grandTotal ?? Number.MAX_VALUE;
                    const bTotal = b.grandTotal ?? Number.MAX_VALUE;
                    return aTotal - bTotal;
                  })
                  .slice(0, 3)
                  .map((scenario, idx) => (
                    <div
                      key={scenario.id}
                      className={`p-3 rounded-lg border bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-700 ${
                        scenario.id === calculation.bestScenarioId
                          ? "ring-2 ring-emerald-400 dark:ring-emerald-500"
                          : ""
                      }`}
                    >
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <Ship className="w-4 h-4 text-cyan-500" />
                          <span
                            className="text-sm font-medium text-gray-900 dark:text-white"
                          >
                            {scenario.exportCountryIso3} →{" "}
                            {calculation.importCountryIso3}
                          </span>
                          <span
                            className="text-xs px-2 py-1 rounded bg-gray-100 dark:bg-gray-700 text-gray-600 dark:text-gray-300"
                          >
                            {scenario.shippingMethod}
                          </span>
                          {scenario.id === calculation.bestScenarioId && (
                            <span className="text-xs px-2 py-1 rounded bg-emerald-500 text-white font-medium">
                              Best
                            </span>
                          )}
                        </div>
                        <div
                          className={`text-sm font-semibold ${
                            scenario.id === calculation.bestScenarioId
                              ? "text-emerald-500"
                              : "text-gray-900 dark:text-white"
                          }`}
                        >
                          {formatMoney(scenario.grandTotal)}
                        </div>
                      </div>
                      {scenario.breakdown && (
                        <div className="mt-2 grid grid-cols-2 md:grid-cols-4 gap-2 text-xs">
                          <div
                            className="text-gray-600 dark:text-gray-400"
                          >
                            Goods: {formatMoney(scenario.breakdown.goodsValue)}
                          </div>
                          <div
                            className="text-gray-600 dark:text-gray-400"
                          >
                            Duties:{" "}
                            {formatMoney(
                              scenario.breakdown.adValorem +
                                scenario.breakdown.specificDuty +
                                scenario.breakdown.otherDuties
                            )}
                          </div>
                          <div
                            className="text-gray-600 dark:text-gray-400"
                          >
                            Fees:{" "}
                            {formatMoney(
                              scenario.breakdown.mpf + scenario.breakdown.hmf
                            )}
                          </div>
                          <div
                            className="text-gray-600 dark:text-gray-400"
                          >
                            Shipping:{" "}
                            {formatMoney(scenario.breakdown.freightCost)}
                          </div>
                        </div>
                      )}
                    </div>
                  ))}
                {calculation.scenarios.length > 3 && (
                  <div className="text-center">
                    <button
                      type="button"
                      onClick={() => handleView(calculationId)}
                      className="text-sm text-cyan-500 hover:text-cyan-600 font-medium"
                    >
                      View all {calculation.scenarios.length} scenarios →
                    </button>
                  </div>
                )}
              </div>
            </div>

            {/* Notes */}
            {calculation.notes && (
              <div>
                <h4
                  className="text-sm font-semibold mb-2 text-gray-900 dark:text-white"
                >
                  Notes
                </h4>
                <p
                  className="text-sm text-gray-600 dark:text-gray-400"
                >
                  {calculation.notes}
                </p>
              </div>
            )}
          </div>
        </td>
      </tr>
    );
  };

  const handlePreviousPage = () => {
    if (currentPage > 0) {
      setCurrentPage(currentPage - 1);
    }
  };

  const handleNextPage = () => {
    if (currentPage < totalPages - 1) {
      setCurrentPage(currentPage + 1);
    }
  };

  return (
    <div
      className="shadow rounded-lg bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-700"
    >
      <div
        className="px-6 py-4 border-b border-gray-200 dark:border-gray-700"
      >
        <div className="flex items-center justify-between mb-4">
          <div>
            <h3
              className="text-lg font-medium text-gray-900 dark:text-white"
            >
              Calculation History
            </h3>
            <p
              className="mt-1 text-sm text-gray-500 dark:text-gray-400"
            >
              View and manage your saved tariff calculations
            </p>
          </div>
          {totalElements > 0 && (
            <div
              className="text-sm text-gray-500 dark:text-gray-400"
            >
              {totalElements} calculation{totalElements !== 1 ? "s" : ""} saved
            </div>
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
            <div className="text-red-500">Error loading calculations</div>
          </div>
        ) : (
          <>
            <div
              className="overflow-x-auto shadow ring-opacity-5 rounded-lg bg-white dark:bg-gray-800"
            >
              <table
                className="min-w-full divide-y divide-gray-300 dark:divide-gray-700"
              >
                <thead className="bg-gray-50 dark:bg-gray-700">
                  <tr>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Calculation
                    </th>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Product & Route
                    </th>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Scenarios
                    </th>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Total Cost
                    </th>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Date
                    </th>
                    <th
                      className="px-6 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500 dark:text-gray-300"
                    >
                      Actions
                    </th>
                  </tr>
                </thead>
                <tbody
                  className="divide-y bg-white dark:bg-gray-800 divide-gray-200 dark:divide-gray-700"
                >
                  {calculations.length === 0 ? (
                    <tr>
                      <td
                        colSpan={6}
                        className="px-6 py-8 text-center text-gray-500 dark:text-gray-400"
                      >
                        <Calculator className="w-12 h-12 mx-auto mb-3 opacity-50" />
                        <div className="text-lg font-medium mb-1">
                          No saved calculations yet
                        </div>
                        <div className="text-sm">
                          Complete a calculation and save it to see it here
                        </div>
                      </td>
                    </tr>
                  ) : (
                    calculations.map((calc) => (
                      <React.Fragment key={calc.id}>
                        <tr
                          className="transition-colors hover:bg-gray-50 dark:hover:bg-gray-700"
                        >
                          <td className="px-6 py-4">
                            <div>
                              <div
                                className="text-sm font-medium text-gray-900 dark:text-white"
                              >
                                {calc.calculationName || "Unnamed Calculation"}
                              </div>
                              {calc.bestScenarioName && (
                                <div
                                  className="text-xs mt-1 text-gray-500 dark:text-gray-400"
                                >
                                  Best: {calc.bestScenarioName}
                                </div>
                              )}
                            </div>
                          </td>
                          <td className="px-6 py-4">
                            <div className="space-y-1">
                              {calc.productName && (
                                <div
                                  className="text-sm text-gray-900 dark:text-white"
                                >
                                  {calc.productName}
                                </div>
                              )}
                              {calc.htsCode && (
                                <div
                                  className="text-xs font-mono text-gray-500 dark:text-gray-400"
                                >
                                  HTS: {calc.htsCode}
                                </div>
                              )}
                              {calc.importCountryIso3 && (
                                <div
                                  className="flex items-center gap-1 text-xs text-gray-500 dark:text-gray-400"
                                >
                                  <Globe className="w-3 h-3" />→{" "}
                                  {calc.importCountryIso3}
                                </div>
                              )}
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap">
                            <div
                              className="inline-flex items-center gap-1 px-2 py-1 rounded text-xs bg-cyan-100 dark:bg-cyan-900 text-cyan-800 dark:text-cyan-200"
                            >
                              <Ship className="w-3 h-3" />
                              {calc.scenarioCount} scenario
                              {calc.scenarioCount !== 1 ? "s" : ""}
                            </div>
                          </td>
                          <td
                            className="px-6 py-4 whitespace-nowrap text-sm font-semibold text-emerald-600 dark:text-emerald-400"
                          >
                            <div className="flex items-center gap-1">
                              <DollarSign className="w-4 h-4" />
                              {formatMoney(calc.bestScenarioTotal)}
                            </div>
                          </td>
                          <td
                            className="px-6 py-4 whitespace-nowrap text-sm text-gray-600 dark:text-gray-300"
                          >
                            <div className="flex items-center gap-1">
                              <Calendar className="w-3 h-3" />
                              {formatDate(calc.createdAt)}
                            </div>
                          </td>
                          <td className="px-6 py-4 whitespace-nowrap text-right text-sm font-medium">
                            <div className="flex items-center justify-end gap-2">
                              <button
                                type="button"
                                onClick={() => toggleExpand(calc.id)}
                                className={`text-gray-600 hover:text-gray-900 dark:text-gray-400 dark:hover:text-gray-300 ${
                                  expandedRow === calc.id
                                    ? "bg-gray-100 dark:bg-gray-700"
                                    : ""
                                } p-1 rounded`}
                                title={
                                  expandedRow === calc.id
                                    ? "Collapse"
                                    : "Expand details"
                                }
                              >
                                {expandedRow === calc.id ? (
                                  <ChevronUp className="h-4 w-4" />
                                ) : (
                                  <ChevronDown className="h-4 w-4" />
                                )}
                              </button>
                              <button
                                type="button"
                                onClick={() => handleEdit(calc.id)}
                                className="text-blue-600 hover:text-blue-900 dark:text-blue-400 dark:hover:text-blue-300"
                                title="Edit name and notes"
                              >
                                <Pencil className="h-4 w-4" />
                              </button>
                              <button
                                type="button"
                                onClick={() => handleView(calc.id)}
                                className="text-cyan-600 hover:text-cyan-900 dark:text-cyan-400 dark:hover:text-cyan-300"
                                title="View full details"
                              >
                                <Eye className="h-4 w-4" />
                              </button>
                              <button
                                type="button"
                                onClick={() => setShowDeleteConfirm(calc.id)}
                                disabled={deleteMutation.isPending}
                                className="text-red-600 hover:text-red-900 dark:text-red-400 dark:hover:text-red-300 disabled:opacity-50"
                                title="Delete calculation"
                              >
                                <Trash2 className="h-4 w-4" />
                              </button>
                            </div>
                          </td>
                        </tr>
                        {expandedRow === calc.id && (
                          <ExpandedRowDetails calculationId={calc.id} />
                        )}
                      </React.Fragment>
                    ))
                  )}
                </tbody>
              </table>
            </div>

            {/* Pagination */}
            {totalPages > 1 && (
              <div className="flex items-center justify-between mt-4">
                <div
                  className="text-sm text-gray-500 dark:text-gray-400"
                >
                  Page {currentPage + 1} of {totalPages}
                </div>
                <div className="flex gap-2">
                  <button
                    type="button"
                    onClick={handlePreviousPage}
                    disabled={currentPage === 0}
                    className="px-3 py-2 text-sm font-medium rounded-lg border transition-all disabled:opacity-50 disabled:cursor-not-allowed bg-white dark:bg-gray-700 text-gray-700 dark:text-white border-gray-300 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-600"
                  >
                    <ChevronLeft className="w-4 h-4" />
                  </button>
                  <button
                    type="button"
                    onClick={handleNextPage}
                    disabled={currentPage >= totalPages - 1}
                    className="px-3 py-2 text-sm font-medium rounded-lg border transition-all disabled:opacity-50 disabled:cursor-not-allowed bg-white dark:bg-gray-700 text-gray-700 dark:text-white border-gray-300 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-600"
                  >
                    <ChevronRight className="w-4 h-4" />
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
        <DialogContent
          className="bg-white dark:bg-gray-800 border-gray-200 dark:border-gray-600"
        >
          <DialogHeader>
            <DialogTitle className="text-gray-900 dark:text-white">
              Delete Calculation
            </DialogTitle>
            <DialogDescription
              className="text-gray-500 dark:text-gray-400"
            >
              Are you sure you want to delete this calculation? This action
              cannot be undone.
            </DialogDescription>
          </DialogHeader>

          <DialogFooter>
            <button
              type="button"
              onClick={() => setShowDeleteConfirm(null)}
              className="px-4 py-2 text-sm font-medium border rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-cyan-500 transition-colors bg-white dark:bg-gray-700 text-gray-700 dark:text-white border-gray-300 dark:border-gray-600 hover:bg-gray-50 dark:hover:bg-gray-600"
            >
              Cancel
            </button>
            <button
              type="button"
              onClick={() =>
                showDeleteConfirm && handleDelete(showDeleteConfirm)
              }
              disabled={deleteMutation.isPending}
              className="px-4 py-2 text-sm font-medium text-white bg-red-600 hover:bg-red-700 border border-transparent rounded-md focus:outline-none focus:ring-2 focus:ring-offset-2 focus:ring-red-500 disabled:opacity-50"
            >
              {deleteMutation.isPending ? "Deleting..." : "Delete Calculation"}
            </button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Edit Dialog */}
      {editingCalculationId !== null && (
        <EditCalculationDialogWrapper
          calculationId={editingCalculationId}
          onClose={() => setEditingCalculationId(null)}
          onSave={handleSaveEdit}
          isSaving={updateMutation.isPending}
        />
      )}
    </div>
  );
}

// Wrapper component to fetch full calculation data for editing
function EditCalculationDialogWrapper({
  calculationId,
  onClose,
  onSave,
  isSaving,
}: {
  calculationId: number;
  onClose: () => void;
  onSave: (name: string, notes: string) => void;
  isSaving: boolean;
}) {
  const { data: calculation, isLoading } =
    useSavedCalculationQuery(calculationId);

  if (isLoading || !calculation) {
    return null;
  }

  return (
    <EditCalculationDialog
      open={true}
      onOpenChange={(open) => !open && onClose()}
      currentName={calculation.calculationName || ""}
      currentNotes={calculation.notes || ""}
      onSave={onSave}
      isSaving={isSaving}
    />
  );
}
